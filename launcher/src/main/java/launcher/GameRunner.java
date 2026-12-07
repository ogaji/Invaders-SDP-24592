package launcher;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.ArrayList;
import java.nio.file.StandardOpenOption;
import java.time.Instant;
import playtest.PlaytestOptions;
import java.util.Locale;

final class GameRunner {
    static Process start(Installation.Installed game, Path directory) throws IOException {
        return start(game, directory, null);
    }

    static Process start(Installation.Installed game, Path directory, PlaytestOptions options) throws IOException {
        if (options != null) PlaytestLaunch.requireSupportedGame(game.jar());
        Path saves = options == null ? directory.resolve("saves") : PlaytestLaunch.profile(directory, options);
        Files.createDirectories(saves);
        // Separate JVM: the launcher never loads game classes or locks the active game JAR itself.
        ProcessBuilder builder = new ProcessBuilder(command(game.jar(), saves, options));
        builder.directory(saves.toFile());
        builder.redirectErrorStream(true);
        Path log = options == null ? directory.resolve("game.log") : saves.resolve("game.log");
        if (options != null) Files.writeString(log, "\n" + Instant.now() + " TEST MODE: game=" + game.version()
                + ", sha256=" + game.sha256() + ", " + options.setup() + "\n",
                StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        builder.redirectOutput(ProcessBuilder.Redirect.appendTo(log.toFile()));
        return builder.start();
    }

    static List<String> command(Path jar, Path saves) {
        return command(jar, saves, null);
    }

    static List<String> command(Path jar, Path saves, PlaytestOptions options) {
        boolean windows = System.getProperty("os.name").toLowerCase(Locale.ROOT).startsWith("windows");
        Path java = Path.of(System.getProperty("java.home"), "bin", windows ? "java.exe" : "java");
        // Windows Java 17 can lose characters outside the active code page in command-line
        // arguments. The working directory is passed through the Unicode process API;
        // paths within this installation can therefore stay relative and ASCII here.
        Path relativeJar = saves.toAbsolutePath().normalize().relativize(jar.toAbsolutePath().normalize());
        List<String> command = new ArrayList<>(List.of(java.toString(), "-Dfile.encoding=UTF-8", "-Dinvaders.storageDir=."));
        if (options != null) command.add("-D" + PlaytestOptions.PROFILE_PROPERTY + "=.");
        if (options != null && windows) {
            // The Windows Java launcher checks -jar with the unresolved cwd + relative
            // path, which can exceed MAX_PATH even when the actual JAR path does not.
            // The class loader handles this relative path correctly and keeps Unicode
            // installation paths and the isolated working directory intact.
            command.addAll(List.of("-cp", relativeJar.toString(), "engine.Core"));
        } else {
            command.addAll(List.of("-jar", relativeJar.toString()));
        }
        if (options != null) command.addAll(options.arguments());
        return List.copyOf(command);
    }
}
