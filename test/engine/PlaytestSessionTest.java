package engine;

import audio.AudioControls;
import audio.AudioManager;
import campaign.CampaignUpgrades;
import currency.PlayerAssets;
import entity.ShipSkin;
import entity.ShipType;
import event.DefeatedEnemyType;
import event.EnemyDefeatedEvent;
import event.GameplayEventPublisher;
import java.awt.event.KeyEvent;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.prefs.Preferences;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import playtest.PlaytestOptions;
import records.Achievement;
import records.RunRecord;
import records.RunSession;
import shop.ShopController;
import static org.junit.jupiter.api.Assertions.*;

class PlaytestSessionTest {
    private static final PlaytestOptions SETUP = new PlaytestOptions(7, "TANK", "NORMAL", 2, false, 3, "hyperfire");
    @TempDir Path temporary;

    @Test void realRewardsItemsRecordsAndSettingsSurviveRestartWithoutTouchingNormalProgress() throws Exception {
        Path home = Files.createDirectories(temporary.resolve("home/.space-invaders")).getParent();
        Path normal = Files.createDirectories(temporary.resolve("normal"));
        Path normalRecords = home.resolve(".space-invaders/records-achievements.properties");
        Files.writeString(normal.resolve(FileManager.ASSETS_FILENAME), "normal assets sentinel");
        Files.writeString(normal.resolve("scores"), "normal scores sentinel");
        Files.writeString(normalRecords, "normal records sentinel");
        Path profile = profile();
        child("write", profile, home);
        child("read", profile, home);
        child("normal", normal, home);
        assertEquals("normal assets sentinel", Files.readString(normal.resolve(FileManager.ASSETS_FILENAME)));
        assertEquals("normal scores sentinel", Files.readString(normal.resolve("scores")));
        assertEquals("normal records sentinel", Files.readString(normalRecords));
    }

    @Test void partialSetupFailsWithoutOverwritingExistingTestData() throws Exception {
        Path profile = profile();
        Files.writeString(profile.resolve(FileManager.ASSETS_FILENAME), "partial sentinel");
        child("partial", profile, Files.createDirectories(temporary.resolve("home")));
        assertEquals("partial sentinel", Files.readString(profile.resolve(FileManager.ASSETS_FILENAME)));
        assertFalse(Files.exists(profile.resolve("initialized.txt")));
    }

    @Test void choosingInGameSeedsTheCurrentCatalogWithoutHardCodingItems() throws Exception {
        var setup = new PlaytestOptions(7, "TANK", "NORMAL", 2, false, 3, "choose");
        Path profile = Files.createDirectories(temporary.resolve("playtests").resolve(setup.profileName()));
        Files.writeString(profile.resolve(PlaytestOptions.MARKER), setup.setup());
        child("choose", profile, Files.createDirectories(temporary.resolve("home")));
    }

    private Path profile() throws Exception {
        Path profile = Files.createDirectories(temporary.resolve("playtests").resolve(SETUP.profileName()));
        Files.writeString(profile.resolve(PlaytestOptions.MARKER), SETUP.setup());
        return profile;
    }

    private void child(String mode, Path work, Path home) throws Exception {
        String executable = System.getProperty("os.name").startsWith("Windows") ? "java.exe" : "java";
        List<String> command = new ArrayList<>();
        command.add(Path.of(System.getProperty("java.home"), "bin", executable).toString());
        String agent = System.getProperty("invaders.test.coverageAgent");
        if (agent != null) {
            Matcher destination = Pattern.compile("destfile=([^,]+)").matcher(agent);
            assertTrue(destination.find());
            Path coverage = Path.of(destination.group(1)).toAbsolutePath().normalize();
            command.add(destination.replaceFirst(Matcher.quoteReplacement("destfile="
                    + work.toAbsolutePath().normalize().relativize(coverage))));
        }
        command.addAll(List.of("-Djava.awt.headless=true", "-Dfile.encoding=UTF-8",
                "-Dstdout.encoding=UTF-8", "-Dstderr.encoding=UTF-8", "-Dinvaders.storageDir=.",
                "-Duser.home=" + home.toAbsolutePath()));
        if (!mode.equals("normal")) command.add("-D" + PlaytestOptions.PROFILE_PROPERTY + "=.");
        String classpath = System.getProperty("invaders.test.classpath", System.getProperty("java.class.path"));
        String absoluteClasspath = java.util.Arrays.stream(classpath.split(Pattern.quote(File.pathSeparator)))
                .map(entry -> Path.of(entry).toAbsolutePath().toString()).collect(java.util.stream.Collectors.joining(File.pathSeparator));
        command.addAll(List.of("-cp", absoluteClasspath, PlaytestSessionTest.class.getName(), mode));
        Path log = temporary.resolve(mode + ".log");
        Process process = new ProcessBuilder(command).directory(work.toFile()).redirectErrorStream(true)
                .redirectOutput(log.toFile()).start();
        try {
            assertTrue(process.waitFor(25, TimeUnit.SECONDS), "Child test timed out");
            assertEquals(0, process.exitValue(), Files.readString(log));
        } finally {
            if (process.isAlive()) { process.destroyForcibly(); process.waitFor(5, TimeUnit.SECONDS); }
        }
    }

    public static void main(String[] args) throws Exception {
        String mode = args[0];
        Path here = Path.of("").toRealPath();
        if (mode.equals("normal")) {
            PlaytestSession.configure(new String[0]);
            assertNull(PlaytestSession.options());
            assertEquals(here.resolve(FileManager.ASSETS_FILENAME), FileManager.resolveStoragePath(FileManager.ASSETS_FILENAME));
            assertEquals(Path.of(System.getProperty("user.home"), ".space-invaders", "records-achievements.properties"),
                    PlaytestSession.recordsFile());
            assertEquals(Preferences.userNodeForPackage(GameplayConfig.class).absolutePath(),
                    PlaytestSession.preferencesFor(GameplayConfig.class).absolutePath());
            return;
        }
        PlaytestOptions selected = mode.equals("choose")
                ? new PlaytestOptions(7, "TANK", "NORMAL", 2, false, 3, "choose") : SETUP;
        String[] options = selected.arguments().toArray(String[]::new);
        if (mode.equals("partial")) {
            assertThrows(IOException.class, () -> PlaytestSession.configure(options));
            return;
        }
        Preferences normalSettings = Preferences.userNodeForPackage(GameplayConfig.class);
        Preferences normalAudio = Preferences.userNodeForPackage(AudioControls.class);
        String difficultyBefore = normalSettings.get("difficulty", "missing");
        String fireBefore = normalSettings.get("fire", "missing");
        String volumeBefore = normalAudio.get("bgmVolume", "missing");
        PlaytestSession.configure(options);
        assertEquals(here.resolve(FileManager.ASSETS_FILENAME), FileManager.resolveStoragePath(FileManager.ASSETS_FILENAME));
        assertEquals(here.resolve("records-achievements.properties"), PlaytestSession.recordsFile());
        assertEquals(GameplayConfig.NORMAL, GameplayConfig.getDifficulty());
        PlayerAssets assets = new PlayerAssets();
        ShopController shop = Core.initializeShop(assets, Core.getFileManager());
        if (mode.equals("choose")) {
            assertNull(PlaytestSession.preparedItem(assets.snapshot()));
            for (var consumable : item.ConsumableType.values())
                assertEquals(3, assets.snapshot().getItemQuantities().get(consumable.getId()));
            assertEquals(item.ConsumableType.values().length, assets.snapshot().getItemQuantities().size());
            assertEquals(difficultyBefore, normalSettings.get("difficulty", "missing"));
            PlaytestSession.preferencesFor(Core.class).parent().removeNode();
            Preferences.userRoot().flush();
            return;
        }
        var service = Core.initializeRecords(PlaytestSession.recordsFile(), shop);
        try {
            if (mode.equals("write")) {
                assertEquals(1000, assets.getBalance());
                assertFalse(service.hasClearedCampaign());
                assertNotNull(PlaytestSession.preparedItem(assets.snapshot()));
                assertEquals(3, assets.snapshot().getItemQuantities().get("item.hyperfire"));
                var stage = Core.createCampaignStage(new GameState(7, 0, 2, 0, 0), 448, 520, ShipType.TANK,
                        new RunSession("test"), CampaignUpgrades.from(assets.snapshot()));
                assertEquals(2, stage.getGameState().getLivesRemaining());
                assertTrue(shop.consumeItem("item.hyperfire"));
                CampaignRewards rewards = new CampaignRewards(assets, Core.getFileManager());
                rewards.startRun("assisted");
                GameplayEventPublisher events = new GameplayEventPublisher();
                try (var subscription = rewards.subscribe(events, 8)) {
                    var defeat = new EnemyDefeatedEvent("assisted", "boss", DefeatedEnemyType.BOSS_STAGE_EIGHT);
                    events.publish(defeat);
                    events.publish(defeat);
                }
                assertEquals(1015, assets.getBalance());
                service.startRun("assisted");
                assertTrue(service.enemyDefeated("assisted", "boss", DefeatedEnemyType.BOSS_STAGE_EIGHT));
                assertTrue(service.completeRun(new RunRecord("assisted", 123, 1, 1000, System.currentTimeMillis()), true));
                assertTrue(shop.isSkinAvailableForShip(ShipType.TANK, ShipSkin.DREADNOUGHT));
                assertTrue(ControlsConfig.setKey(ControlsConfig.FIRE, KeyEvent.VK_F2));
                AudioManager.setBGMVolume(17);
                AudioControls.saveBGMVolume();
                PlaytestSession.preferencesFor(Core.class).flush();
                PlaytestSession.preferencesFor(AudioControls.class).flush();
            } else {
                assertEquals(1015, assets.getBalance(), "Reopening must not reseed Credits");
                assertEquals(2, assets.snapshot().getItemQuantities().get("item.hyperfire"));
                assertTrue(service.hasClearedCampaign(), "Actual progress replaces the initial seed state");
                assertEquals(123, service.getHighestScore());
                assertTrue(shop.isSkinAvailableForShip(ShipType.TANK, ShipSkin.DREADNOUGHT));
                long unlockedAt = service.getUnlockTime(Achievement.STAGE_EIGHT_BOSS);
                service.startRun("repeat");
                service.enemyDefeated("repeat", "boss", DefeatedEnemyType.BOSS_STAGE_EIGHT);
                assertEquals(unlockedAt, service.getUnlockTime(Achievement.STAGE_EIGHT_BOSS));
                assertFalse(service.getCurrentRunUnlocks().contains(Achievement.STAGE_EIGHT_BOSS));
                assertEquals(KeyEvent.VK_F2, ControlsConfig.getKey(ControlsConfig.FIRE));
                assertEquals(17, AudioControls.loadBGMVolume());
            }
            assertEquals(difficultyBefore, normalSettings.get("difficulty", "missing"));
            assertEquals(fireBefore, normalSettings.get("fire", "missing"));
            assertEquals(volumeBefore, normalAudio.get("bgmVolume", "missing"));
        } finally { service.close(); }
        assertNull(service.getSaveError());
        if (mode.equals("read")) {
            PlaytestSession.preferencesFor(Core.class).parent().removeNode();
            Preferences.userRoot().flush();
        }
    }
}
