import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/** General-purpose helpers for writing explicit build tasks. */
public final class BuildUtils {
    private BuildUtils() {}

    public static List<String> strings(List<Path> paths) {
        List<String> result = new ArrayList<>();
        for (Path path : paths) result.add(path.toString());
        return result;
    }

    /** Human-readable command representation; execution still uses argument arrays, never a shell. */
    public static String displayCommand(List<String> command) {
        List<String> quoted = new ArrayList<>();
        for (String arg : command) quoted.add(quote(arg));
        return String.join(" ", quoted);
    }

    private static String quote(String value) {
        if (value.matches("[A-Za-z0-9_./:=+-]+")) return value;
        return "'" + value.replace("'", "'\\''") + "'";
    }
}
