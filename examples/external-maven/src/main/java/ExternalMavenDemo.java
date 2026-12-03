public final class ExternalMavenDemo {
    private ExternalMavenDemo() {}

    public static void main(String[] args) {
        System.out.println("Built and launched by Maven; args=" + String.join(" ", args));
    }
}
