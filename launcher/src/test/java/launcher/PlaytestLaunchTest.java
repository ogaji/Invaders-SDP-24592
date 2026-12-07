package launcher;

import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;
import java.util.concurrent.TimeUnit;
import java.util.jar.Attributes;
import java.util.jar.JarEntry;
import java.util.jar.JarOutputStream;
import java.util.jar.Manifest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import playtest.PlaytestOptions;
import static org.junit.jupiter.api.Assertions.*;

class PlaytestLaunchTest {
    @TempDir Path temporary;

    @Test void testArgumentsRequireAnExplicitPlayAndDoNotChangeNormalDefaults() {
        var args = new java.util.ArrayList<>(PlaytestOptions.preset(7).arguments());
        args.add("--play");
        assertEquals(PlaytestOptions.preset(7), LaunchOptions.parse(args.toArray(String[]::new), "test/game").playtest());
        assertNull(LaunchOptions.parse(new String[] {"--play"}, "test/game").playtest());
        assertThrows(IllegalArgumentException.class, () -> LaunchOptions.parse(
                new String[] {"--test-preset", "stage7"}, "test/game"));
        assertThrows(IllegalArgumentException.class, () -> LaunchOptions.parse(
                new String[] {"--check-only", "--test-preset", "stage7"}, "test/game"));
    }

    @Test void actualChildJvmReceivesSetupInAnIsolatedPersistentUnicodeProfile() throws Exception {
        Path installation = Files.createDirectories(temporary.resolve("게임 테스트 with spaces"));
        Path normal = Files.createDirectories(installation.resolve("saves"));
        Files.writeString(normal.resolve("player_assets.properties"), "normal assets");
        var setup = new PlaytestOptions(7, "TANK", "HARD", 1, true, 3, "hyperfire");
        Path jar = gameJar(true);
        var game = new Installation.Installed("main-test", jar, "a".repeat(64));
        Path profile = installation.resolve("playtests").resolve(setup.profileName());
        run(GameRunner.start(game, installation, setup));
        Properties received = new Properties();
        try (InputStream input = Files.newInputStream(profile.resolve("child-context.properties"))) { received.load(input); }
        assertEquals(".", received.getProperty("testProfile"));
        assertEquals(setup.setup(), received.getProperty("arguments"));
        assertEquals(profile.toRealPath().toString(), Files.readString(profile.resolve("child-process.txt")));
        Files.writeString(profile.resolve("records-achievements.properties"), "test progress");
        run(GameRunner.start(game, installation, setup));
        assertEquals("test progress", Files.readString(profile.resolve("records-achievements.properties")));
        assertEquals("normal assets", Files.readString(normal.resolve("player_assets.properties")));
        assertFalse(Files.exists(normal.resolve("child-process.txt")));
        String log = Files.readString(profile.resolve("game.log"));
        assertTrue(log.contains("game=main-test"));
        assertTrue(log.contains("sha256=" + "a".repeat(64)));
        assertTrue(log.contains(setup.setup()));

        run(GameRunner.start(game, installation));
        try (InputStream input = Files.newInputStream(normal.resolve("child-context.properties"))) { received.load(input); }
        assertEquals("", received.getProperty("arguments"));
        assertEquals("", received.getProperty("testProfile"));
        assertEquals("normal assets", Files.readString(normal.resolve("player_assets.properties")));
    }

    @Test void oldGameIsRejectedBeforeCreatingOrLaunchingATestProfile() throws Exception {
        var game = new Installation.Installed("0.5.1", gameJar(false), "hash");
        var failure = assertThrows(java.io.IOException.class,
                () -> GameRunner.start(game, temporary, PlaytestOptions.preset(5)));
        assertTrue(failure.getMessage().contains("does not support"));
        assertFalse(Files.exists(temporary.resolve("playtests")));
        run(GameRunner.start(game, temporary));
        assertTrue(Files.exists(temporary.resolve("saves/child-process.txt")));
    }

    @Test void deepInstallationLaunchesEvenWhenUnresolvedRelativeJarPathExceedsWindowsLimit() throws Exception {
        String directoryName = "deep-" + "x".repeat(Math.max(1, 145 - temporary.toString().length()));
        Path installation = Files.createDirectories(temporary.resolve(directoryName));
        Path cache = Files.createDirectories(installation.resolve("versions/main-test"));
        Path jar = Files.copy(gameJar(true), cache.resolve("a".repeat(64) + ".jar"));
        var setup = new PlaytestOptions(7, "TANK", "NORMAL", 2, true, 3, "choose");
        Path profile = installation.resolve("playtests").resolve(setup.profileName());
        assertTrue(jar.toString().length() < 260);
        assertTrue(profile.toString().length() + 1 + profile.relativize(jar).toString().length() >= 260);

        Process process = GameRunner.start(new Installation.Installed("main-test", jar, "a".repeat(64)),
                installation, setup);
        try {
            assertTrue(process.waitFor(15, TimeUnit.SECONDS));
            assertEquals(0, process.exitValue(), Files.readString(profile.resolve("game.log")));
        } finally { if (process.isAlive()) process.destroyForcibly(); }
        assertEquals(profile.toRealPath().toString(), Files.readString(profile.resolve("child-process.txt")));
    }

    @Test void unmarkedOrMismatchedDirectoriesAreNeverOverwritten() throws Exception {
        var setup = PlaytestOptions.preset(5);
        Path profile = Files.createDirectories(temporary.resolve("playtests").resolve(setup.profileName()));
        Files.writeString(profile.resolve("player_assets.properties"), "keep me");
        assertThrows(java.io.IOException.class, () -> PlaytestLaunch.profile(temporary, setup));
        Files.writeString(profile.resolve(PlaytestOptions.MARKER), "another setup");
        assertThrows(java.io.IOException.class, () -> PlaytestLaunch.profile(temporary, setup));
        assertEquals("keep me", Files.readString(profile.resolve("player_assets.properties")));
    }

    private Path gameJar(boolean supported) throws Exception {
        Path jar = temporary.resolve(supported ? "supported.jar" : "old.jar");
        Manifest manifest = new Manifest();
        Attributes attributes = manifest.getMainAttributes();
        attributes.putValue("Manifest-Version", "1.0");
        attributes.putValue("Main-Class", "engine.Core");
        if (supported) attributes.putValue("Invaders-Playtest-Protocol", PlaytestOptions.PROTOCOL);
        try (JarOutputStream output = new JarOutputStream(Files.newOutputStream(jar), manifest);
                InputStream input = getClass().getResourceAsStream("/engine/Core.class")) {
            assertNotNull(input);
            output.putNextEntry(new JarEntry("engine/Core.class"));
            input.transferTo(output);
            output.closeEntry();
        }
        return jar;
    }

    private void run(Process process) throws Exception {
        try {
            assertTrue(process.waitFor(15, TimeUnit.SECONDS));
            assertEquals(0, process.exitValue());
        } finally { if (process.isAlive()) process.destroyForcibly(); }
    }
}
