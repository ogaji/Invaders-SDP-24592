package engine;

import currency.PlayerAssetsState;
import entity.ShipType;
import item.ConsumableType;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HashSet;
import java.util.HexFormat;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.prefs.Preferences;
import playtest.PlaytestOptions;
import records.Achievement;
import records.ProfileSnapshot;
import records.ProfileStore;
import shop.PermanentUpgrade;
import shop.ShopProduct;

/** Opt-in assisted setup; gameplay, rewards and saving still use the ordinary services. */
public final class PlaytestSession {
    private static PlaytestOptions options;
    private static Path directory;
    private PlaytestSession() { }

    public static void configure(String[] args) throws IOException {
        var parsed = PlaytestOptions.parse(args);
        if (!parsed.remaining().isEmpty())
            throw new IllegalArgumentException("Unknown game options: " + parsed.remaining());
        String profile = System.getProperty(PlaytestOptions.PROFILE_PROPERTY);
        if (parsed.options() == null) {
            if (profile != null) throw new IllegalArgumentException("A test profile needs explicit test options.");
            return;
        }
        if (profile == null) throw new IllegalArgumentException("Start test presets from the launcher to isolate saves.");
        Path target = Path.of(profile).toAbsolutePath().normalize();
        var setup = parsed.options();
        if (!target.getFileName().toString().equals(setup.profileName())
                || Files.isSymbolicLink(target) || !target.toRealPath().equals(target)
                || !Files.readString(target.resolve(PlaytestOptions.MARKER)).equals(setup.setup()))
            throw new IOException("Test profile does not match the requested setup. Start it from the launcher.");
        options = setup;
        directory = target;
        System.setProperty("invaders.storageDir", directory.toString());
        initializeProfile();
        GameplayConfig.setDifficulty(PlaytestOptions.DIFFICULTIES.indexOf(options.difficulty()));
        System.out.println("TEST MODE / assisted setup: " + options.setup());
        System.out.println("Test profile: " + directory);
        if (options.stage() == 8)
            System.out.println("Direct Stage 8 access is assisted and does not verify normal eligibility.");
    }

    private static void initializeProfile() throws IOException {
        Path ready = directory.resolve("initialized.txt");
        Path assets = directory.resolve(FileManager.ASSETS_FILENAME);
        Path records = recordsFile();
        if (Files.exists(ready)) {
            if (!Files.exists(assets) || !Files.exists(records))
                throw new IOException("Test profile data is missing. Restore it or use a fresh test profile.");
            System.out.println("Reusing saved test progress; seed Credits, items and clear state are not reset.");
            return;
        }
        if (Files.exists(assets) || Files.exists(records))
            throw new IOException("Incomplete test setup. Move this test profile aside before creating it again.");
        Set<String> unlocks = new HashSet<>();
        for (ShipType ship : ShipType.values()) unlocks.add(ShopProduct.shipId(ship));
        for (PermanentUpgrade upgrade : PermanentUpgrade.values())
            for (int tier = 1; tier <= options.upgrades(); tier++) unlocks.add(upgrade.getProductId(tier));
        Map<String, Integer> items = new java.util.HashMap<>();
        if (options.loadout().equals("choose")) {
            for (ConsumableType type : ConsumableType.values()) items.put(type.getId(), 3);
        } else if (!options.loadout().equals("none")) {
            items.put("item." + options.loadout(), 3);
        }
        Core.getFileManager().savePlayerAssets(new PlayerAssetsState(1000, unlocks, items));
        new ProfileStore(records).write(new ProfileSnapshot(List.of(), options.cleared()
                ? Map.of(Achievement.FIRST_CAMPAIGN_CLEAR.getId(), System.currentTimeMillis()) : Map.of()));
        Files.writeString(ready, "Seeded once for assisted testing.\n", StandardOpenOption.CREATE_NEW);
        System.out.println("Seeded test profile: 1000 Credits, all ships, requested upgrades, item inventory=" + items);
    }

    public static PlaytestOptions options() { return options; }

    public static Path recordsFile() {
        return directory == null ? Path.of(System.getProperty("user.home"), ".space-invaders", "records-achievements.properties")
                : directory.resolve("records-achievements.properties");
    }

    /** Windows preferences live in the registry, so changing user.home alone cannot isolate settings. */
    public static Preferences preferencesFor(Class<?> type) {
        if (directory == null) return Preferences.userNodeForPackage(type);
        try {
            String key = HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256")
                    .digest(directory.toString().getBytes(StandardCharsets.UTF_8)));
            return Preferences.userRoot().node("/space-invaders-playtests/" + key + "/" + type.getPackageName());
        } catch (NoSuchAlgorithmException e) { throw new IllegalStateException(e); }
    }

    static ConsumableType preparedItem(PlayerAssetsState assets) {
        if (options.loadout().equals("none") || options.loadout().equals("choose")) return null;
        String id = "item." + options.loadout();
        ConsumableType item = ConsumableType.forId(id);
        if (item == null) throw new IllegalStateException("This game does not support test item " + id);
        if (assets.getItemQuantities().getOrDefault(id, 0) > 0) return item;
        Core.getLogger().info("Test item inventory is empty; starting without a prepared item. Buy more in the test Shop.");
        return null;
    }

    static void logRun(ShipType ship, PlayerAssetsState assets, int stage, int lives,
            boolean cleared, ConsumableType preparedItem) {
        String version = Core.class.getPackage().getImplementationVersion();
        Core.getLogger().info("TEST MODE run: build=" + (version == null ? "development classes" : version)
                + ", stage=" + stage + ", ship=" + ship + ", difficulty=" + GameplayConfig.getDifficulty()
                + ", lives=" + lives + ", prior-clear=" + cleared
                + ", Hull=" + PermanentUpgrade.HULL.getLevel(assets)
                + ", Engine=" + PermanentUpgrade.ENGINE.getLevel(assets)
                + ", Reloader=" + PermanentUpgrade.RELOADER.getLevel(assets)
                + ", loadout=" + preparedItem + ", Credits=" + assets.getBalance());
    }
}
