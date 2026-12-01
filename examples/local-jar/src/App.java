import demo.lib.Greeter;

public final class App {
    private App() {}
    public static void main(String[] args) {
        System.out.println(Greeter.greet(args.length == 0 ? "world" : String.join(" ", args)));
    }
}
