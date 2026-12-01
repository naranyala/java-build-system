public final class Main {
    private Main() {}

    public static void main(String[] args) {
        System.out.println("Default main selected");
    }

    public static final class AlternateMain {
        private AlternateMain() {}

        public static void main(String[] args) {
            System.out.println("Alternate main selected");
            System.out.println("Assertions enabled: " + assertionsEnabled());
            System.out.println("Arguments: " + String.join(" | ", args));
        }

        private static boolean assertionsEnabled() {
            boolean enabled = false;
            assert enabled = true;
            return enabled;
        }
    }
}
