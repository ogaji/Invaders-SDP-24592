# Records & Achievements — v1.0.0

The achievement and normal Campaign qualification rules below are unchanged from v0.5.1. See the [v1.0.0 release record](RELEASE_1.0.0.md) for later changes and accepted test evidence.

## View records and achievements

From the main menu, highlight **Records & Achievements** with Up/Down and press **Space**. Use Left/Right to switch between **Run Records** and **Achievements**. Press **Esc** or **Space** to return to the main menu.

Campaign runs that end in a clear or defeat are recorded. Confirming **Give Up** returns you to the main menu without creating a completed-run record. Achievements already unlocked are retained. Active playtime excludes countdowns, pauses, and stage-ending sequences.

Achievement notices appear for about three seconds each in a centered banner below the countdown area and above the ship's lane. The results screen lists achievements unlocked during the run.

## Achievements

| Achievement | How to unlock it |
| --- | --- |
| First Flight | Complete your first recorded run. |
| First Contact | Defeat your first enemy. |
| Ace Pilot | Defeat 20 enemies in one run. |
| Still Flying | Survive 60 seconds of active play in one run. |
| Top That | Finish a run with a score higher than your previous best. |
| First Campaign Clear | Clear Stage 7 for the first time. Your first successful Campaign ends at Stage 7. |
| Final Boss Down | Defeat the Stage 8 boss. The first defeat unlocks Dreadnought for the fleet. |

To reach Stage 8, start a later Campaign with **First Campaign Clear** already recorded, then finish Stage 7 with **at least two lives remaining**. Dreadnought ownership is shared across compatible ships, and each ship saves its equipped skin separately.

## Saved data and mode availability

Completed runs and achievement unlock times are saved in `~/.space-invaders/records-achievements.properties`. Player assets, including Credits, skin ownership, and each ship's equipped skin, are saved separately.

Endless, also called Infinite Mode, was removed from the active build on 18 November 2026. See the [Endless Mode archive](../archive/endless/README.md). For current Campaign controls, pause settings, and Give Up behavior, see the [v1.0.0 Player Guide](PLAYER_GUIDE.md).

## Historical verification — 15 October 2026

The [original development and verification record](https://github.com/ogaji/Invaders-SDP-24592/blob/3b712b5c9ac76b4f85aff64e38647a30ead71f31/docs/records-achievements.md) preserves the October integration baseline, test results, and the behavior documented at that time.

Test / Debug uses a separate persistent records file inside its test profile. Assisted direct Stage 8 entry does not prove normal qualification, and test unlocks do not transfer to normal play. See [test-profile isolation](PLAYTEST_DEBUG.md#saved-state-and-repeat-tests).

For the completed v1.0.0 playtest and acceptance record, see [GitHub issue #63](https://github.com/ogaji/Invaders-SDP-24592/issues/63) and [SCRUM-56](https://hancode.atlassian.net/browse/SCRUM-56).
