import java.util.ArrayList;
import java.util.List;

/** Parsed options for the run task. */
public record RunOptions(String mainClass, List<String> jvmArgs, List<String> applicationArgs) {
    public static RunOptions parse(String[] args) {
        String mainClass = "Main";
        List<String> jvm = new ArrayList<>();
        List<String> app = new ArrayList<>();
        boolean appMode = false;
        for (int i = 1; i < args.length; i++) {
            if (!appMode && args[i].equals("--")) appMode = true;
            else if (!appMode && args[i].equals("--main")) {
                if (++i >= args.length) throw new IllegalArgumentException("--main requires a class name");
                mainClass = args[i];
            } else if (!appMode && args[i].equals("--jvm")) {
                if (++i >= args.length) throw new IllegalArgumentException("--jvm requires an option");
                jvm.add(args[i]);
            } else if (appMode) app.add(args[i]);
            else throw new IllegalArgumentException("unknown run option '" + args[i] + "'; use -- before application arguments");
        }
        return new RunOptions(mainClass, List.copyOf(jvm), List.copyOf(app));
    }
}
