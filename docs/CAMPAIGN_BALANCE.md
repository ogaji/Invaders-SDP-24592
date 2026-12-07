# Campaign balance follow-up (#71)

These are development changes after v0.5.1, proposed from [playtest report #70](https://github.com/ogaji/Invaders-SDP-24592/issues/70).
The baseline is v0.5.1 (`b7423cd`); the branch starts at main `c5af64f`, whose later changes are documentation only.

## Selected adjustments

| Area | v0.5.1 | Proposed | Reason |
| --- | --- | --- | --- |
| Speedster base movement | 4 px/frame | 3 px/frame | Finer positioning; still faster than Standard (2) and Tank (1). With Engine MAX: 7 to 6. |
| Speedster firing interval | 400 ms | 400 ms | Preserve rapid fire and its ship trade-off. |
| Stage 5/7 Boss B phase-3 interval | 750 ms | 975 ms | More time between low-health volleys. |
| Boss B rapid-fire interval | 300 ms | 585 ms | Reduce overlapping volleys during the 3-second special. |
| Boss B special warning | 800 ms | 1,000 ms | Longer reaction window. |
| Boss B phase-3 spread | 9 bullets / 120 degrees | 7 bullets / 120 degrees | Increase adjacent gaps from 15 to 20 degrees. Bullet speed stays 4.5. |
| Stage 7 movement parameter | 2 | 8 | Lower parameter means faster movement; full Normal formation moves 7 instead of 11 pixels per movement tick. |
| Stage 7 shooting interval | 500 ms | 800 ms | Reduce combined minion/aimed-shot pressure without changing projectile speed. |
| Energy Shield shop entry | Not purchasable | 25 Credits, 15 seconds | Tank can prepare a shield instead of depending on drops. |

The shield appears in the pre-run loadout only for Heavy Tank. It remains in inventory until successfully used and is consumed once through the existing save path. Standard and Speedster retain their shield restriction.

## Bonus-life proposal

The current Campaign already grants a capped bonus life on **entry to stages 3 and 6**, not after stage 6. This change keeps that behavior rather than granting a second nearby life. Adding another life would also alter the practical difficulty of the Stage 8 two-life requirement. Revisit only with follow-up playtest evidence.

Last-life bullet speed, Stage 8 access (prior clear and at least two lives at the end of stage 7), boss rewards, one-time achievements and save formats are unchanged. Boss A and the Stage 8 boss keep their attack settings. Difficulty still scales formation timing using the existing Easy/Normal/Hard multipliers; boss timing remains independent of that selection as before.

## Validation and playtest record

Automated checks exercise the real boss attack interval including the rapid-fire buff, spread gaps and unchanged projectile speeds, shield purchase/reload/use, incompatible loadouts, progression boundaries, ship upgrades and the existing last-life/pause/reward regressions.

The original Normal/MAX report recorded Standard 1/5 and Speedster 2/5 at stage 5, and Tank 2/5 at stage 7. Those are tester-reported **baseline** results, not measurements of this change. Automated checks cannot establish the new completion rate or whether the difficulty feels right.

Follow-up normal-combat runs should record build, difficulty, ship, all three upgrade tiers, loadout, attempts, clears, lives and observations. Cover the reported Normal cases first, then relevant Easy/Hard and other-ship regressions. Label any assisted stage setup separately and link results in [#63](https://github.com/ogaji/Invaders-SDP-24592/issues/63). Do not replace existing v0.5.1 reports.
