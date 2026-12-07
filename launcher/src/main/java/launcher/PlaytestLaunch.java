package launcher;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.jar.JarFile;
import playtest.PlaytestOptions;

final class PlaytestLaunch {
    private PlaytestLaunch() { }

    static void requireSupportedGame(Path game) throws IOException {
        try (JarFile jar = new JarFile(game.toFile())) {
            if (jar.getManifest() != null && PlaytestOptions.PROTOCOL.equals(
                    jar.getManifest().getMainAttributes().getValue("Invaders-Playtest-Protocol"))) return;
        }
        throw new IOException("This game build does not support test presets. Update the game or use normal Play.");
    }

    static Path profile(Path installation, PlaytestOptions options) throws IOException {
        Path root = installation.toRealPath().resolve("playtests");
        makeDirectory(root);
        Path profile = root.resolve(options.profileName());
        if (Files.exists(profile, LinkOption.NOFOLLOW_LINKS)) {
            checkDirectory(profile);
            if (!Files.isRegularFile(profile.resolve(PlaytestOptions.MARKER), LinkOption.NOFOLLOW_LINKS)
                    || !Files.readString(profile.resolve(PlaytestOptions.MARKER)).equals(options.setup()))
                throw new IOException("Test profile setup does not match. Move that test profile aside and retry.");
        } else {
            Files.createDirectory(profile);
            Files.writeString(profile.resolve(PlaytestOptions.MARKER), options.setup(), StandardOpenOption.CREATE_NEW);
        }
        return profile;
    }

    private static void makeDirectory(Path directory) throws IOException {
        if (!Files.exists(directory, LinkOption.NOFOLLOW_LINKS)) Files.createDirectory(directory);
        checkDirectory(directory);
    }

    private static void checkDirectory(Path directory) throws IOException {
        if (!Files.isDirectory(directory, LinkOption.NOFOLLOW_LINKS) || Files.isSymbolicLink(directory)
                || !directory.toRealPath().equals(directory))
            throw new IOException("Test profiles must use their own directories, without linked folders.");
    }
}
