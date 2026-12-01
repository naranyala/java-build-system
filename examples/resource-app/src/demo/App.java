package demo;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

public final class App {
    private App() {}

    public static String greeting(String name) {
        return "Hello, " + name + "!";
    }

    public static String loadMessage() throws IOException {
        try (InputStream input = App.class.getResourceAsStream("/message.txt")) {
            if (input == null) throw new IOException("message.txt resource is missing");
            return new String(input.readAllBytes(), StandardCharsets.UTF_8).trim();
        }
    }

    public static void main(String[] args) throws IOException {
        String name = args.length == 0 ? "world" : String.join(" ", args);
        System.out.println(greeting(name));
        System.out.println(loadMessage());
    }

    public static final class AppTest {
        private AppTest() {}
        public static void main(String[] args) throws Exception {
            assert App.greeting("Ada").equals("Hello, Ada!");
            assert App.loadMessage().equals("A resource copied into the class output.");
            System.out.println("All example checks passed.");
        }
    }
}
