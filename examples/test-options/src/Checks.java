public final class Checks {
    private Checks() {}

    public static int add(int left, int right) { return left + right; }

    public static void main(String[] args) {
        System.out.println("Run the checks with: java build.java test");
    }

    public static final class TestRunner {
        private TestRunner() {}

        public static void main(String[] args) {
            assert Checks.add(20, 22) == 42 : "addition check failed";
            System.out.println("Assertions enabled; test arguments: " + String.join(" | ", args));
            System.out.println("custom JVM property: " + System.getProperty("sample.mode", "unset"));
        }
    }
}
