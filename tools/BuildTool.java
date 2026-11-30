import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

/** CLI and task orchestration for the manual build system. */
public final class BuildTool {
    private static final Path ROOT = Paths.get("").toAbsolutePath();
    private static final Path SOURCE_DIR = ROOT.resolve("src");
    private static final Path BUILD_DIR = ROOT.resolve("build");
    private static final Path CLASSES_DIR = BUILD_DIR.resolve("classes");
    private static final String DEFAULT_MAIN = "Main";

    private BuildTool() {}

    public static void main(String[] args) {
        try {
            int status = execute(args);
            if (status != 0) System.exit(status);
        } catch (IllegalArgumentException e) {
            System.err.println("error: " + e.getMessage());
            System.exit(2);
        } catch (IOException e) {
            System.err.println("error: " + e.getMessage());
            System.exit(1);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.err.println("error: interrupted");
            System.exit(130);
        }
    }

    private static int execute(String[] args) throws IOException, InterruptedException {
        String task = args.length == 0 ? "build" : args[0];
        switch (task) {
            case "help", "--help", "-h" -> { BuildHelp.print(); return 0; }
            case "build" -> { build(); return 0; }
            case "run" -> {
                RunOptions options = RunOptions.parse(args);
                build();
                List<String> command = new ArrayList<>(List.of("java"));
                command.addAll(options.jvmArgs());
                command.addAll(List.of("-cp", CLASSES_DIR.toString(), options.mainClass()));
                command.addAll(options.applicationArgs());
                return CommandRunner.run(command, ROOT);
            }
            case "clean" -> { FileUtils.deleteTree(BUILD_DIR); System.out.println("cleaned build/"); return 0; }
            case "doctor" -> { doctor(); return 0; }
            case "sources" -> { listSources(); return 0; }
            case "exec" -> {
                if (args.length < 2 || !args[1].equals("--"))
                    throw new IllegalArgumentException("usage: exec -- <command> [args...]");
                return CommandRunner.run(List.of(args).subList(2, args.length), ROOT);
            }
            default -> { System.err.println("Unknown task: " + task); BuildHelp.print(); return 2; }
        }
    }

    private static void build() throws IOException, InterruptedException {
        List<Path> sources = FileUtils.javaFiles(SOURCE_DIR);
        if (sources.isEmpty()) throw new IOException("No .java files found under " + SOURCE_DIR);
        FileUtils.deleteTree(CLASSES_DIR);
        FileUtils.createDirectories(CLASSES_DIR);
        List<String> command = new ArrayList<>(List.of("javac", "-encoding", "UTF-8", "-d", CLASSES_DIR.toString()));
        command.addAll(BuildUtils.strings(sources));
        System.out.println("compile: " + BuildUtils.displayCommand(command));
        int status = CommandRunner.run(command, ROOT);
        if (status != 0) throw new IOException("javac failed with exit code " + status);
        System.out.println("built " + sources.size() + " source file(s) -> " + ROOT.relativize(CLASSES_DIR));
    }

    private static void doctor() throws IOException, InterruptedException {
        System.out.println("Project root: " + ROOT);
        System.out.println("Source directory: " + SOURCE_DIR + (FileUtils.exists(SOURCE_DIR) ? " (found)" : " (missing)"));
        CommandRunner.run(List.of("java", "-version"), ROOT);
        CommandRunner.run(List.of("javac", "-version"), ROOT);
    }

    private static void listSources() throws IOException {
        List<Path> sources = FileUtils.javaFiles(SOURCE_DIR);
        if (sources.isEmpty()) { System.out.println("No Java sources found."); return; }
        for (Path source : sources) System.out.println(ROOT.relativize(source));
        System.out.println(sources.size() + " source file(s)");
    }
}
