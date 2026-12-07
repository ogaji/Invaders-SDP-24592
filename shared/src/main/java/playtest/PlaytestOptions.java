package playtest;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/** Version-1 launch contract shared by the independent launcher and game JARs. */
public record PlaytestOptions(int stage, String ship, String difficulty, int lives,
        boolean cleared, int upgrades, String loadout) {
    public static final String PROTOCOL = "1";
    public static final String PROFILE_PROPERTY = "invaders.playtest.profile";
    public static final String MARKER = "playtest-setup.txt";
    public static final List<String> SHIPS = List.of("STANDARD", "SPEEDSTER", "TANK");
    public static final List<String> DIFFICULTIES = List.of("EASY", "NORMAL", "HARD");
    public static final List<String> LOADOUTS = List.of("none", "hyperfire", "cluster-grenade", "choose");
    private static final Set<String> FLAGS = Set.of("--test-preset", "--test-ship", "--test-difficulty",
            "--test-lives", "--test-cleared", "--test-upgrades", "--test-loadout");

    public PlaytestOptions {
        if (stage != 5 && stage != 7 && stage != 8)
            throw new IllegalArgumentException("Test stage must be 5, 7 or 8.");
        if (!SHIPS.contains(ship)) throw new IllegalArgumentException("Test ship must be standard, speedster or tank.");
        if (!DIFFICULTIES.contains(difficulty)) throw new IllegalArgumentException("Test difficulty must be easy, normal or hard.");
        if (upgrades < 0 || upgrades > 3) throw new IllegalArgumentException("Test upgrade tier must be 0 to 3.");
        if (lives < 1 || lives > maximumLives(ship, upgrades))
            throw new IllegalArgumentException("Test lives must be between 1 and " + maximumLives(ship, upgrades) + ".");
        if (!LOADOUTS.contains(loadout)) throw new IllegalArgumentException("Test loadout must be none, hyperfire, cluster-grenade or choose.");
    }

    public static PlaytestOptions preset(int stage) {
        return new PlaytestOptions(stage, stage == 5 ? "STANDARD" : "TANK", "NORMAL",
                stage == 5 ? 7 : 2, stage != 5, 3, "none");
    }

    public static int maximumLives(String ship, int upgrades) {
        return switch (ship) {
            case "STANDARD" -> 4 + upgrades;
            case "SPEEDSTER" -> 3 + upgrades;
            case "TANK" -> 5 + upgrades;
            default -> throw new IllegalArgumentException("Unknown test ship: " + ship);
        };
    }

    public record Parsed(PlaytestOptions options, List<String> remaining) { }

    public static Parsed parse(String[] args) {
        Map<String, String> values = new LinkedHashMap<>();
        List<String> remaining = new ArrayList<>();
        for (int i = 0; i < args.length; i++) {
            if (!args[i].startsWith("--test-")) { remaining.add(args[i]); continue; }
            String flag = args[i];
            if (!FLAGS.contains(flag)) throw new IllegalArgumentException("Unknown test option: " + flag);
            if (++i >= args.length || args[i].startsWith("--"))
                throw new IllegalArgumentException(flag + " needs a value.");
            if (values.putIfAbsent(flag, args[i]) != null)
                throw new IllegalArgumentException("Repeated test option: " + flag);
        }
        if (values.isEmpty()) return new Parsed(null, List.copyOf(remaining));
        String preset = values.get("--test-preset");
        if (preset == null || !Set.of("stage5", "stage7", "stage8").contains(preset))
            throw new IllegalArgumentException("Use --test-preset stage5, stage7 or stage8.");
        PlaytestOptions defaults = preset(Integer.parseInt(preset.substring(5)));
        String ship = values.getOrDefault("--test-ship", defaults.ship).toUpperCase(Locale.ROOT);
        String difficulty = values.getOrDefault("--test-difficulty", defaults.difficulty).toUpperCase(Locale.ROOT);
        int upgrades = number(values.getOrDefault("--test-upgrades", "3"), "upgrade tier");
        String lifeValue = values.getOrDefault("--test-lives", defaults.stage == 5 ? "max" : "2");
        int lives = lifeValue.equals("max") ? maximumLives(ship, upgrades) : number(lifeValue, "lives");
        String cleared = values.getOrDefault("--test-cleared", Boolean.toString(defaults.cleared));
        if (!cleared.equals("true") && !cleared.equals("false"))
            throw new IllegalArgumentException("--test-cleared must be true or false.");
        return new Parsed(new PlaytestOptions(defaults.stage, ship, difficulty, lives,
                Boolean.parseBoolean(cleared), upgrades, values.getOrDefault("--test-loadout", "none")),
                List.copyOf(remaining));
    }

    private static int number(String text, String field) {
        try { return Integer.parseInt(text); }
        catch (NumberFormatException e) { throw new IllegalArgumentException("Invalid test " + field + ": " + text); }
    }

    public List<String> arguments() {
        return List.of("--test-preset", "stage" + stage, "--test-ship", ship.toLowerCase(Locale.ROOT),
                "--test-difficulty", difficulty.toLowerCase(Locale.ROOT), "--test-lives", Integer.toString(lives),
                "--test-cleared", Boolean.toString(cleared), "--test-upgrades", Integer.toString(upgrades),
                "--test-loadout", loadout);
    }

    public String profileName() {
        return "stage" + stage + "-" + ship.toLowerCase(Locale.ROOT) + "-" + difficulty.toLowerCase(Locale.ROOT)
                + "-l" + lives + "-c" + (cleared ? 1 : 0) + "-u" + upgrades + "-" + loadout;
    }

    public String setup() { return String.join(" ", arguments()); }
}
