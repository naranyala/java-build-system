/** CLI help text. */
public final class BuildHelp {
    private BuildHelp() {}

    public static void print() {
        System.out.println("Usage: java build.java [task]");
        System.out.println("Tasks:");
        System.out.println("  build                         Compile src/**/*.java");
        System.out.println("  run [--main CLASS] [--jvm OPT] [-- ARGS...]");
        System.out.println("                                Build and run the application");
        System.out.println("  clean                         Remove generated build output");
        System.out.println("  sources                       List discovered Java source files");
        System.out.println("  doctor                        Check project and JDK setup");
        System.out.println("  exec -- COMMAND [ARGS...]     Run an external command in project root");
        System.out.println("  help                          Show this help (default task: build)");
    }
}
