package demo;

public final class Launcher {
    private Launcher() {}

    public static void main(String[] args) {
        System.out.println(Formatter.format(args.length == 0 ? "sample" : String.join(" ", args)));
    }

    private static final class Formatter {
        private static String format(String value) { return "[custom output] " + value; }
    }
}
