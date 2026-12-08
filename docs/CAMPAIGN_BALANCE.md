# Campaign balance — v1.0.0

These adjustments shipped in [v1.0.0](https://github.com/ogaji/Invaders-SDP-24592/releases/tag/v1.0.0) through [PR #73](https://github.com/ogaji/Invaders-SDP-24592/pull/73), following [playtest report #70](https://github.com/ogaji/Invaders-SDP-24592/issues/70) and [implementation issue #71](https://github.com/ogaji/Invaders-SDP-24592/issues/71). The comparison baseline is v0.5.1 (`b7423cd`); the final source is `ff416b91ae210de605bea5c401ea62500641d347`, also used by RC1.

## Selected adjustments

| Area | v0.5.1 | v1.0.0 | Reason |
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

## Bonus-life decision

The current Campaign already grants a capped bonus life on **entry to stages 3 and 6**, not after stage 6. This change keeps that behavior rather than granting a second nearby life. Adding another life would also alter the practical difficulty of the Stage 8 two-life requirement. Revisit only with follow-up playtest evidence.

Last-life bullet speed, Stage 8 access (prior clear and at least two lives at the end of stage 7), boss rewards, one-time achievements and save formats are unchanged. Boss A and the Stage 8 boss keep their attack settings. Difficulty still scales formation timing using the existing Easy/Normal/Hard multipliers; boss timing remains independent of that selection as before.

## Validation and playtest record

Automated checks exercise the real boss attack interval including the rapid-fire buff, spread gaps and unchanged projectile speeds, shield purchase/reload/use, incompatible loadouts, progression boundaries, ship upgrades and the existing last-life/pause/reward regressions.

The original Normal/MAX report recorded Standard 1/5 and Speedster 2/5 at stage 5, and Tank 2/5 at stage 7. Those are tester-reported **baseline** results, not measurements of this change. Automated checks cannot establish the new completion rate or whether the difficulty feels right.

The [RC1 verification](https://github.com/ogaji/Invaders-SDP-24592/issues/63#issuecomment-7479656009) separates controlled automated checks from a Stage 5 smoke session. The later [PM manual confirmation](https://github.com/ogaji/Invaders-SDP-24592/issues/63#issuecomment-7479760759) completed the remaining balance, Campaign/boss and usability checks and found the difficulty manageable. It did not provide new per-ship attempt/clear counts. [Final acceptance and deployment](RELEASE_1.0.0.md#acceptance-and-deployment-evidence) are complete; the original v0.5.1 reports remain unchanged.

For future balance reports, open a new issue and include build, difficulty, ship, all three upgrade tiers, loadout, attempts, clears, lives and observations. Label assisted stage setups separately; do not treat automated checks as a measured completion rate.
