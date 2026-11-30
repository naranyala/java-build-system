import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;
import java.nio.file.Files;

/** Bootstrap: compile the hand-written build tool, then pass it the requested task. */
public final class build {
    private build() {}

    public static void main(String[] args) throws Exception {
        Path root = Paths.get("").toAbsolutePath();
        Path toolSources = root.resolve("tools");
        Path toolClasses = root.resolve("build/tool-classes");
        Files.createDirectories(toolClasses);
        List<Path> sources;
        try (Stream<Path> files = Files.walk(toolSources)) {
            sources = files.filter(p -> Files.isRegularFile(p) && p.toString().endsWith(".java"))
                    .sorted().toList();
        }
        if (sources.isEmpty()) throw new IOException("No build tool sources found under " + toolSources);
        List<String> compile = new ArrayList<>(List.of("javac", "-encoding", "UTF-8", "-d", toolClasses.toString()));
        for (Path source : sources) compile.add(source.toString());
        int compileStatus = new ProcessBuilder(compile).directory(root.toFile()).inheritIO().start().waitFor();
        if (compileStatus != 0) System.exit(compileStatus);

        List<String> command = new ArrayList<>(List.of("java", "-cp", toolClasses.toString(), "BuildTool"));
        for (String arg : args) command.add(arg);
        int status = new ProcessBuilder(command).directory(root.toFile()).inheritIO().start().waitFor();
        if (status != 0) System.exit(status);
    }
}
