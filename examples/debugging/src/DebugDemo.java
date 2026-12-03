public final class DebugDemo {
    private DebugDemo() {}

    public static void main(String[] args) {
        String name = args.length == 0 ? "debugger" : args[0];
        int breakpointHere = name.length(); // Set a breakpoint here and inspect name/length.
        System.out.println("Hello, " + name + " (length=" + breakpointHere + ")");
    }
}
