package engine;

/** A real child JVM entry point for testing launcher arguments and persistent storage. */
public final class Core {
    public static void main(String[] args) throws Exception {
        java.nio.file.Path saves = java.nio.file.Path.of(System.getProperty("invaders.storageDir"));
        java.util.Properties context = new java.util.Properties();
        context.setProperty("arguments", String.join(" ", args));
        context.setProperty("testProfile", System.getProperty("invaders.playtest.profile", ""));
        try (var output = java.nio.file.Files.newOutputStream(saves.resolve("child-context.properties"))) {
            context.store(output, "Observed child JVM setup");
        }
        java.nio.file.Files.writeString(saves.resolve("child-process.txt"),
                java.nio.file.Path.of("").toAbsolutePath().toString());
    }
}
