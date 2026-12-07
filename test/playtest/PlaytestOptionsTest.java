package playtest;

import campaign.CampaignUpgrades;
import currency.PlayerAssetsState;
import entity.ShipType;
import java.util.HashSet;
import java.util.Map;
import org.junit.jupiter.api.Test;
import shop.PermanentUpgrade;
import static org.junit.jupiter.api.Assertions.*;

class PlaytestOptionsTest {
    @Test void everyPresetShipDifficultyAndTierRoundTripsWithinTheRealGameLifeCap() {
        for (int stage : new int[] {5, 7, 8})
            for (String ship : PlaytestOptions.SHIPS)
                for (String difficulty : PlaytestOptions.DIFFICULTIES)
                    for (int tier = 0; tier <= 3; tier++) {
                        var unlocks = new HashSet<String>();
                        for (int i = 1; i <= tier; i++) unlocks.add(PermanentUpgrade.HULL.getProductId(i));
                        int actualMax = CampaignUpgrades.from(new PlayerAssetsState(0, unlocks, Map.of()))
                                .getMaxLives(ShipType.valueOf(ship));
                        assertEquals(actualMax, PlaytestOptions.maximumLives(ship, tier));
                        var setup = new PlaytestOptions(stage, ship, difficulty, actualMax, true, tier, "none");
                        assertEquals(setup, PlaytestOptions.parse(setup.arguments().toArray(String[]::new)).options());
                    }
    }

    @Test void invalidPartialAndRepeatedInputsAreRejected() {
        for (String[] args : new String[][] {
                {"--test-preset", "stage1"}, {"--test-preset"}, {"--test-ship", "tank"},
                {"--test-preset", "stage5", "--test-lives", "0"},
                {"--test-preset", "stage5", "--test-lives", "8"},
                {"--test-preset", "stage5", "--test-upgrades", "-1"},
                {"--test-preset", "stage5", "--test-upgrades", "four"},
                {"--test-preset", "stage5", "--test-cleared", "yes"},
                {"--test-preset", "stage5", "--test-difficulty", "impossible"},
                {"--test-preset", "stage5", "--test-loadout", "godmode"},
                {"--test-preset", "stage5", "--test-preset", "stage7"},
                {"--test-unknown", "true"}
        }) assertThrows(IllegalArgumentException.class, () -> PlaytestOptions.parse(args));
        assertNull(PlaytestOptions.parse(new String[0]).options());
    }
}
