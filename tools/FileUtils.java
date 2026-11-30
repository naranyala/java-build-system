import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Stream;

/** Small filesystem helpers shared by build tasks. */
public final class FileUtils {
    private FileUtils() {}

    public static boolean exists(Path path) { return Files.exists(path); }
    public static void createDirectories(Path path) throws IOException { Files.createDirectories(path); }

    public static List<Path> javaFiles(Path root) throws IOException {
        if (!Files.isDirectory(root)) throw new IOException("Missing source directory: " + root);
        try (Stream<Path> paths = Files.walk(root)) {
            return paths.filter(Files::isRegularFile)
                    .filter(path -> path.toString().endsWith(".java"))
                    .sorted().toList();
        }
    }

    public static void deleteTree(Path root) throws IOException {
        if (!Files.exists(root)) return;
        try (Stream<Path> paths = Files.walk(root)) {
            for (Path path : paths.sorted(Comparator.reverseOrder()).toList()) Files.delete(path);
        }
    }
}
