import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Properties;
import java.util.Set;
import java.util.stream.Stream;

/** Single-file entry point and build utility. Run with: java build.java [task] */
public final class build {
    private build() {}
    public static void main(String[] args) { BuildTool.main(args); }
}

final class BuildTool {
    private static final Path ROOT = Paths.get("").toAbsolutePath();
    private static final Path BUILD_DIR = ROOT.resolve("build");
    private static final Properties CONFIG = loadConfig();
    private static final List<Path> SOURCE_DIRS = pathListSetting("source.dirs", "source.dir", "src");
    private static final Path CLASSES_DIR = pathSetting("output.dir", "build/classes");
    private static final Path TEST_CLASSES_DIR = BUILD_DIR.resolve("test-classes");
    private static final Path TEST_DIR = pathSetting("test.dir", "test");
    private static final List<Path> RESOURCES_DIRS = pathListSetting("resources.dirs", "resources.dir", "resources");
    private static final String MAIN = CONFIG.getProperty("main.class", "Main");
    private static final String TEST_MAIN = CONFIG.getProperty("test.main", "");
    private static final String JAR_NAME = CONFIG.getProperty("jar.name", "app.jar");

    private BuildTool() {}

    public static void main(String[] args) {
        try {
            int status = execute(args);
            if (status != 0) System.exit(status);
        } catch (IllegalArgumentException e) {
            System.err.println("error: " + e.getMessage()); System.exit(2);
        } catch (IOException e) {
            System.err.println("error: " + e.getMessage()); System.exit(1);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt(); System.err.println("error: interrupted"); System.exit(130);
        }
    }

    private static Properties loadConfig() {
        Properties p = new Properties();
        Path file = ROOT.resolve("build.properties");
        if (Files.isRegularFile(file)) try (var in = Files.newInputStream(file)) { p.load(in); }
        catch (IOException e) { throw new IllegalArgumentException("cannot read " + file + ": " + e.getMessage()); }

        Set<String> allowed = Set.of("source.dir", "source.dirs", "output.dir", "test.dir", "test.main",
                "resources.dir", "resources.dirs", "main.class", "javac.options", "classpath",
                "compile.classpath", "runtime.classpath", "jar.name", "jar.manifest", "profile");
        Set<String> declaredProfiles = new HashSet<>();
        for (String key : p.stringPropertyNames()) {
            if (key.startsWith("profile.")) {
                int dot = key.indexOf('.', 8);
                if (dot < 0) throw configError(key, "expected profile.NAME.setting");
                String name = key.substring(8, dot);
                String setting = key.substring(dot + 1);
                if (!name.matches("[A-Za-z0-9_-]+")) throw configError(key, "invalid profile name '" + name + "'");
                if (!allowed.contains(setting) || setting.equals("profile"))
                    throw configError(key, "unknown profile setting '" + setting + "'");
                declaredProfiles.add(name);
            } else if (!allowed.contains(key)) {
                throw configError(key, "unknown property");
            }
        }

        String profile = System.getProperty("build.profile", p.getProperty("profile", "default")).trim();
        if (!profile.equals("default") && !declaredProfiles.contains(profile))
            throw configError("profile", "unknown profile '" + profile + "'");
        if (!profile.isEmpty() && !profile.equals("default")) {
            String prefix = "profile." + profile + ".";
            for (String key : p.stringPropertyNames())
                if (key.startsWith(prefix)) p.setProperty(key.substring(prefix.length()), p.getProperty(key));
        }
        validateValues(p);
        p.setProperty("build.profile.active", profile.isEmpty() ? "default" : profile);
        return p;
    }

    private static IllegalArgumentException configError(String key, String reason) {
        return new IllegalArgumentException("build.properties: " + reason + " ('" + key + "')");
    }

    private static void validateValues(Properties p) {
        for (String key : List.of("source.dir", "source.dirs", "output.dir", "test.dir",
                "resources.dir", "resources.dirs", "classpath", "compile.classpath", "runtime.classpath",
                "jar.name", "jar.manifest")) {
            String value = p.getProperty(key);
            if (value == null) continue;
            if (value.isBlank()) throw configError(key, "value must not be blank");
            if (key.endsWith(".dirs") || key.endsWith(".classpath")) {
                for (String item : value.split(java.util.regex.Pattern.quote(java.io.File.pathSeparator), -1))
                    if (item.isBlank()) throw configError(key, "contains an empty path entry");
            }
            try {
                if (key.endsWith(".dir") || key.equals("output.dir") || key.equals("jar.manifest")) Paths.get(value);
                if (key.equals("jar.name")) {
                    Path jar = Paths.get(value);
                    if (jar.isAbsolute() || jar.normalize().startsWith(".."))
                        throw configError(key, "must be a relative path inside build/");
                }
            } catch (java.nio.file.InvalidPathException e) {
                throw configError(key, "invalid path value '" + value + "'");
            }
        }
        for (String key : List.of("main.class", "test.main")) {
            String value = p.getProperty(key);
            if (value != null && !value.isBlank() && !value.matches("[A-Za-z_$][A-Za-z0-9_$]*(\\.[A-Za-z_$][A-Za-z0-9_$]*)*(\\$[A-Za-z_$][A-Za-z0-9_$]*)*"))
                throw configError(key, "invalid Java class name '" + value + "'");
        }
    }

    private static Path pathSetting(String key, String fallback) {
        Path path = Paths.get(CONFIG.getProperty(key, fallback));
        return (path.isAbsolute() ? path : ROOT.resolve(path)).normalize();
    }

    private static List<Path> pathListSetting(String pluralKey, String singularKey, String fallback) {
        String value = CONFIG.getProperty(pluralKey, CONFIG.getProperty(singularKey, fallback));
        List<Path> paths = new ArrayList<>();
        for (String item : value.split(java.util.regex.Pattern.quote(java.io.File.pathSeparator))) {
            if (!item.isBlank()) {
                Path path = Paths.get(item);
                paths.add((path.isAbsolute() ? path : ROOT.resolve(path)).normalize());
            }
        }
        return List.copyOf(paths);
    }

    private static int execute(String[] args) throws IOException, InterruptedException {
        String task = args.length == 0 ? "build" : args[0];
        switch (task) {
            case "help", "--help", "-h" -> { BuildHelp.print(); return 0; }
            case "build" -> { build(); return 0; }
            case "plan" -> { plan(); return 0; }
            case "run" -> {
                RunOptions options = RunOptions.parse(args, MAIN);
                build();
                return runJava(options.mainClass(), options.jvmArgs(), options.applicationArgs(), runtimePath(CLASSES_DIR));
            }
            case "test" -> { return test(args); }
            case "verify" -> { return verify(); }
            case "jar" -> { build(); return makeJar(); }
            case "clean" -> {
                List<Path> inputs = protectedProjectPaths(); inputs.add(CLASSES_DIR);
                FileUtils.validateClean(BUILD_DIR, inputs); FileUtils.deleteTree(BUILD_DIR);
                System.out.println("cleaned build/"); return 0;
            }
            case "doctor" -> { doctor(); return 0; }
            case "sources" -> { listSources(); return 0; }
            case "exec" -> {
                if (args.length < 2 || !args[1].equals("--")) throw new IllegalArgumentException("usage: exec -- <command> [args...]");
                return CommandRunner.run(List.of(args).subList(2, args.length), ROOT);
            }
            default -> { System.err.println("Unknown task: " + task); BuildHelp.print(); return 2; }
        }
    }

    private static List<Path> protectedProjectPaths() {
        List<Path> paths = new ArrayList<>(SOURCE_DIRS); paths.addAll(RESOURCES_DIRS); paths.add(TEST_DIR); return paths;
    }

    private static List<String> compilerOptions() {
        String value = CONFIG.getProperty("javac.options", "").trim();
        return value.isEmpty() ? List.of() : List.of(value.split("\\s+"));
    }

    private static String classpathSetting(String key, String fallbackKey) throws IOException {
        String value = CONFIG.getProperty(key, CONFIG.getProperty(fallbackKey, "")).trim();
        if (value.isEmpty()) return "";
        List<String> entries = new ArrayList<>();
        for (String entry : value.split(java.util.regex.Pattern.quote(java.io.File.pathSeparator))) {
            if (entry.isBlank()) continue;
            Path path = Paths.get(entry);
            if (!path.isAbsolute()) path = ROOT.resolve(path);
            if (entry.endsWith("*") && (path.getParent() == null || !Files.isDirectory(path.getParent())))
                throw new IOException("Classpath directory does not exist: " + path.getParent());
            if (!entry.endsWith("*") && !Files.exists(path)) throw new IOException("Classpath entry does not exist: " + path);
            entries.add(path.normalize().toString());
        }
        return String.join(java.io.File.pathSeparator, entries);
    }

    private static String runtimePath(Path output) throws IOException {
        String deps = classpathSetting("runtime.classpath", "classpath");
        return output + (deps.isEmpty() ? "" : java.io.File.pathSeparator + deps);
    }

    private static void compile(List<Path> sourceRoots, Path output, String extraClasspath) throws IOException, InterruptedException {
        List<Path> sources = allSources(sourceRoots);
        if (sources.isEmpty()) throw new IOException("No .java files found under " + sourceRoots);
        List<Path> protectedPaths = protectedProjectPaths(); protectedPaths.add(CLASSES_DIR);
        FileUtils.validateBuildOutput(output, BUILD_DIR, protectedPaths);
        FileUtils.deleteTree(output); Files.createDirectories(output);
        List<String> command = new ArrayList<>(List.of("javac", "-encoding", "UTF-8"));
        command.addAll(compilerOptions());
        String dependencies = classpathSetting("compile.classpath", "classpath");
        String cp = extraClasspath;
        if (!dependencies.isEmpty()) cp = cp.isEmpty() ? dependencies : cp + java.io.File.pathSeparator + dependencies;
        if (!cp.isEmpty()) { command.add("-classpath"); command.add(cp); }
        command.addAll(List.of("-d", output.toString())); command.addAll(BuildUtils.strings(sources));
        System.out.println("compile: " + BuildUtils.displayCommand(command));
        int status = CommandRunner.run(command, ROOT);
        if (status != 0) throw new IOException("javac failed with exit code " + status);
        System.out.println("compiled " + sources.size() + " source file(s) -> " + ROOT.relativize(output));
    }

    private static List<Path> allSources(List<Path> roots) throws IOException {
        List<Path> result = new ArrayList<>();
        for (Path root : roots) result.addAll(FileUtils.javaFiles(root));
        result.sort(Path::compareTo); return result;
    }

    private static void build() throws IOException, InterruptedException {
        compile(SOURCE_DIRS, CLASSES_DIR, "");
        for (Path resources : RESOURCES_DIRS) if (Files.isDirectory(resources)) FileUtils.copyTree(resources, CLASSES_DIR);
    }

    private static int verify() throws IOException, InterruptedException {
        if (!TEST_MAIN.isBlank()) return test(new String[]{"test"});
        if (Files.isDirectory(TEST_DIR) && !FileUtils.javaFiles(TEST_DIR).isEmpty())
            throw new IOException("test sources exist but test.main is not configured");
        classpathSetting("runtime.classpath", "classpath"); build(); return 0;
    }

    private static int test(String[] args) throws IOException, InterruptedException {
        if (TEST_MAIN.isBlank()) throw new IOException("Set test.main in build.properties to a test runner main class");
        RunOptions options = RunOptions.parse(args, TEST_MAIN); build();
        List<Path> protectedPaths = protectedProjectPaths(); protectedPaths.add(CLASSES_DIR);
        FileUtils.validateBuildOutput(TEST_CLASSES_DIR, BUILD_DIR, protectedPaths);
        if (Files.isDirectory(TEST_DIR) && !FileUtils.javaFiles(TEST_DIR).isEmpty()) compile(List.of(TEST_DIR), TEST_CLASSES_DIR, CLASSES_DIR.toString());
        else FileUtils.deleteTree(TEST_CLASSES_DIR);
        String cp = (Files.isDirectory(TEST_CLASSES_DIR) ? TEST_CLASSES_DIR + java.io.File.pathSeparator : "") + runtimePath(CLASSES_DIR);
        List<String> command = new ArrayList<>(List.of("java", "-ea")); command.addAll(options.jvmArgs());
        command.addAll(List.of("-classpath", cp, options.mainClass())); command.addAll(options.applicationArgs());
        return CommandRunner.run(command, ROOT);
    }

    private static int makeJar() throws IOException, InterruptedException {
        Path jar = BUILD_DIR.resolve(JAR_NAME).normalize();
        List<Path> protectedPaths = protectedProjectPaths(); protectedPaths.add(CLASSES_DIR);
        FileUtils.validateBuildOutput(jar, BUILD_DIR, protectedPaths);
        Files.createDirectories(jar.getParent()); Files.deleteIfExists(jar);
        List<String> command = new ArrayList<>(List.of("jar", "--create", "--file", jar.toString()));
        if (!MAIN.isBlank()) command.addAll(List.of("--main-class", MAIN));
        String manifest = CONFIG.getProperty("jar.manifest", "").trim();
        if (!manifest.isEmpty()) {
            Path manifestPath = Paths.get(manifest); if (!manifestPath.isAbsolute()) manifestPath = ROOT.resolve(manifestPath);
            command.addAll(List.of("--manifest", manifestPath.normalize().toString()));
        }
        command.addAll(List.of("-C", CLASSES_DIR.toString(), "."));
        int status = CommandRunner.run(command, ROOT);
        if (status == 0) System.out.println("created " + ROOT.relativize(jar)); return status;
    }

    private static int runJava(String main, List<String> jvm, List<String> app, String cp) throws IOException, InterruptedException {
        List<String> command = new ArrayList<>(List.of("java")); command.addAll(jvm);
        command.addAll(List.of("-classpath", cp, main)); command.addAll(app); return CommandRunner.run(command, ROOT);
    }

    private static void plan() throws IOException {
        System.out.println("Build plan (no commands executed):");
        System.out.println("  profile:   " + CONFIG.getProperty("build.profile.active", "default"));
        System.out.println("  sources:   " + SOURCE_DIRS); System.out.println("  resources:" + RESOURCES_DIRS);
        System.out.println("  classes:   " + CLASSES_DIR); System.out.println("  main:      " + MAIN);
        System.out.println("  compiler:  javac -encoding UTF-8 " + String.join(" ", compilerOptions()));
        System.out.println("  runtime classpath: " + runtimePath(CLASSES_DIR));
    }

    private static void doctor() throws IOException, InterruptedException {
        System.out.println("Project root: " + ROOT); System.out.println("Source directories: " + SOURCE_DIRS);
        CommandRunner.run(List.of("java", "-version"), ROOT); CommandRunner.run(List.of("javac", "-version"), ROOT);
    }

    private static void listSources() throws IOException {
        List<Path> sources = allSources(SOURCE_DIRS);
        if (sources.isEmpty()) { System.out.println("No Java sources found."); return; }
        for (Path source : sources) System.out.println(ROOT.relativize(source));
        System.out.println(sources.size() + " source file(s)");
    }
}

final class BuildHelp {
    private BuildHelp() {}
    public static void print() {
        System.out.println("Usage: java build.java [task]"); System.out.println("Tasks:");
        System.out.println("  build                         Compile sources and copy resources");
        System.out.println("  plan                          Show configured inputs without executing");
        System.out.println("  run [--main CLASS] [--jvm OPT] [-- ARGS...]");
        System.out.println("                                Build and run the application");
        System.out.println("  test [--main CLASS] [--jvm OPT] [-- ARGS...]");
        System.out.println("                                Run configured test.main with assertions enabled");
        System.out.println("  verify                        Build and run configured tests, if any");
        System.out.println("  jar                           Build an executable JAR"); System.out.println("  clean                         Remove generated build output");
        System.out.println("  sources                       List discovered Java source files");
        System.out.println("  doctor                        Check project and JDK setup");
        System.out.println("  exec -- COMMAND [ARGS...]     Run an external command in project root");
        System.out.println("  help                          Show this help (default task: build)");
        System.out.println("Optional settings are read from build.properties; see README.md.");
    }
}

final class BuildUtils {
    private BuildUtils() {}
    public static List<String> strings(List<Path> paths) {
        List<String> result = new ArrayList<>(); for (Path path : paths) result.add(path.toString()); return result;
    }
    public static String displayCommand(List<String> command) {
        List<String> quoted = new ArrayList<>(); for (String arg : command) quoted.add(quote(arg)); return String.join(" ", quoted);
    }
    private static String quote(String value) {
        if (value.matches("[A-Za-z0-9_./:=+-]+")) return value;
        return "'" + value.replace("'", "'\\''") + "'";
    }
}

final class CommandRunner {
    private CommandRunner() {}
    public static int run(List<String> command, Path workingDirectory) throws IOException, InterruptedException {
        if (command.isEmpty()) throw new IllegalArgumentException("command cannot be empty");
        System.out.println("$ " + BuildUtils.displayCommand(command));
        try { return new ProcessBuilder(command).directory(workingDirectory.toFile()).inheritIO().start().waitFor(); }
        catch (IOException e) { throw new IOException("Could not start '" + command.get(0) + "'. Is it installed and on PATH?", e); }
    }
}

final class FileUtils {
    private FileUtils() {}
    public static List<Path> javaFiles(Path root) throws IOException {
        if (!Files.isDirectory(root)) throw new IOException("Missing source directory: " + root);
        try (Stream<Path> paths = Files.walk(root)) {
            return paths.filter(Files::isRegularFile).filter(path -> path.toString().endsWith(".java")).sorted().toList();
        }
    }
    public static void copyTree(Path source, Path destination) throws IOException {
        try (Stream<Path> paths = Files.walk(source)) {
            for (Path path : paths.toList()) {
                Path target = destination.resolve(source.relativize(path).toString());
                if (Files.isDirectory(path)) Files.createDirectories(target);
                else Files.copy(path, target, java.nio.file.StandardCopyOption.REPLACE_EXISTING);
            }
        }
    }
    public static void validateBuildOutput(Path target, Path buildDir, List<Path> protectedPaths) throws IOException {
        Path build = buildDir.toAbsolutePath().normalize(), output = target.toAbsolutePath().normalize();
        if (output.equals(build) || !output.startsWith(build)) throw new IOException("Refusing destructive output outside build/: " + output);
        validateNoSymlinkPath(output, build);
        for (Path protectedPath : protectedPaths) {
            Path input = protectedPath.toAbsolutePath().normalize();
            if (output.startsWith(input) || input.startsWith(output)) throw new IOException("Build output " + output + " overlaps configured input/output " + input);
        }
    }
    public static void validateClean(Path buildDir, List<Path> protectedPaths) throws IOException {
        Path build = buildDir.toAbsolutePath().normalize();
        if (Files.isSymbolicLink(build)) throw new IOException("Refusing to clean symbolic-link build directory: " + build);
        for (Path protectedPath : protectedPaths) {
            Path input = protectedPath.toAbsolutePath().normalize();
            if (input.startsWith(build) || build.startsWith(input)) throw new IOException("Refusing to clean build/: it overlaps configured path " + input);
        }
    }
    private static void validateNoSymlinkPath(Path target, Path buildDir) throws IOException {
        if (Files.isSymbolicLink(buildDir)) throw new IOException("Refusing output through symbolic-link build directory: " + buildDir);
        Path current = buildDir;
        for (Path part : buildDir.relativize(target)) {
            current = current.resolve(part);
            if (Files.isSymbolicLink(current)) throw new IOException("Refusing output through symbolic link: " + current);
        }
    }
    public static void deleteTree(Path root) throws IOException {
        if (!Files.exists(root)) return;
        try (Stream<Path> paths = Files.walk(root)) {
            for (Path path : paths.sorted(Comparator.reverseOrder()).toList()) Files.delete(path);
        }
    }
}

record RunOptions(String mainClass, List<String> jvmArgs, List<String> applicationArgs) {
    public static RunOptions parse(String[] args) { return parse(args, "Main"); }
    public static RunOptions parse(String[] args, String defaultMain) {
        String mainClass = defaultMain; List<String> jvm = new ArrayList<>(), app = new ArrayList<>(); boolean appMode = false;
        for (int i = 1; i < args.length; i++) {
            if (!appMode && args[i].equals("--")) appMode = true;
            else if (!appMode && args[i].equals("--main")) {
                if (++i >= args.length) throw new IllegalArgumentException("--main requires a class name"); mainClass = args[i];
            } else if (!appMode && args[i].equals("--jvm")) {
                if (++i >= args.length) throw new IllegalArgumentException("--jvm requires an option"); jvm.add(args[i]);
            } else if (appMode) app.add(args[i]);
            else throw new IllegalArgumentException("unknown run option '" + args[i] + "'; use -- before application arguments");
        }
        return new RunOptions(mainClass, List.copyOf(jvm), List.copyOf(app));
    }
}
