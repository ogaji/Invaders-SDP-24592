package boss;

import entity.Boss;
import java.lang.reflect.Field;
import java.util.Random;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class CampaignBossBalanceTest {
    @Test
    void lateBossKeepsARecoveryWindowDuringItsLowHealthSpecial() throws Exception {
        BossAttackConfig config = BossAttackConfig.forType(Boss.BossType.BOSS_B);
        BossAttackSystem attacks = new BossAttackSystem(config, new Random(70));
        attacks.setPhase(3);
        assertEquals(975, attacks.getCurrentIntervalMilliseconds());
        assertNull(attacks.update(224, 100, 224, 450));
        assertTrue(attacks.update(224, 100, 224, 450).isWindup());
        Field windup = BossAttackSystem.class.getDeclaredField("windupCooldown");
        windup.setAccessible(true);
        Field time = engine.Cooldown.class.getDeclaredField("time");
        time.setAccessible(true);
        time.setLong(windup.get(attacks), System.currentTimeMillis() - 2000);
        assertTrue(attacks.update(224, 100, 224, 450).isSpecial());
        assertEquals(585, attacks.getCurrentIntervalMilliseconds());
        assertTrue(attacks.getCurrentIntervalMilliseconds() > 500,
                "Low-health rapid fire must leave at least half a second between volleys");
    }

    @Test
    void lateBossSpreadLeavesWiderGapsWithoutChangingBulletVelocity() {
        BossAttackConfig config = BossAttackConfig.forType(Boss.BossType.BOSS_B);
        Random rolls = new Random(70);
        int spreads = 0;
        for (int attempt = 0; attempt < 100; attempt++) {
            var bullets = config.getPhase(3).pick(rolls).fire(224, 100, 224, 450, 1);
            if (bullets.size() == 1) continue;
            spreads++;
            assertEquals(7, bullets.size());
            for (var bullet : bullets) {
                assertEquals(4.5, Math.hypot(bullet.getSpeedX(), bullet.getSpeedY()), 1e-9);
            }
            double first = Math.atan2(bullets.get(0).getSpeedY(), bullets.get(0).getSpeedX());
            double second = Math.atan2(bullets.get(1).getSpeedY(), bullets.get(1).getSpeedX());
            assertEquals(20, Math.toDegrees(second - first), 1e-8);
        }
        assertTrue(spreads > 0);
    }
}
