public final class Main {
    private Main() {}

    public static void main(String[] args) {
        System.out.println("Basic example");
        for (int i = 0; i < args.length; i++) {
            System.out.println("args[" + i + "] = <" + args[i] + ">");
        }
    }
}
