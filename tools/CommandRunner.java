import java.io.IOException;
import java.nio.file.Path;
import java.util.List;

/** Runs external tools with argument-safe ProcessBuilder invocation. */
public final class CommandRunner {
    private CommandRunner() {}

    public static int run(List<String> command, Path workingDirectory) throws IOException, InterruptedException {
        if (command.isEmpty()) throw new IllegalArgumentException("command cannot be empty");
        System.out.println("$ " + BuildUtils.displayCommand(command));
        try {
            return new ProcessBuilder(command).directory(workingDirectory.toFile()).inheritIO().start().waitFor();
        } catch (IOException e) {
            throw new IOException("Could not start '" + command.get(0) + "'. Is it installed and on PATH?", e);
        }
    }
}
