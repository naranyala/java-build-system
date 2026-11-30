public final class Main {
    private Main() {}

    public static void main(String[] args) {
        System.out.println("Hello from the manual Java build system!");
        if (args.length > 0) {
            System.out.println("Arguments: " + String.join(" ", args));
        }
    }
}
