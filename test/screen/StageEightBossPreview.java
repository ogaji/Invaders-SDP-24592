package screen;

import campaign.CampaignUpgrades;
import engine.Core;
import engine.Frame;
import engine.GameState;
import entity.ShipType;

/** Opens Stage 8 directly for playtesting. */
public final class StageEightBossPreview {
    private StageEightBossPreview() {
    }

    public static void main(final String[] args) {
        ShipType ship = args.length == 0 ? ShipType.STANDARD : ShipType.valueOf(args[0]);
        Frame frame = new Frame(448, 520);
        frame.setTitle("Invaders | Stage 8 Boss Preview");
        Core.getDrawManager().setFrame(frame);
        try {
            frame.setScreen(screen(frame.getWidth(), frame.getHeight(), ship));
        } finally {
            Core.getDrawManager().setFrame(null);
            frame.dispose();
        }
    }

    static GameScreen screen(final int width, final int height, final ShipType ship) {
        GameState state = new GameState(GameScreen.STAGE_EIGHT, 0, ship.getMaxLives(), 0, 0);
        return GameScreen.forStageEightBoss(state, width, height, 60,
                ship, null, CampaignUpgrades.none());
    }
}
