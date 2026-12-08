# Campaign test presets — v1.0.0

This feature shipped in [v1.0.0](https://github.com/ogaji/Invaders-SDP-24592/releases/tag/v1.0.0) through [PR #74](https://github.com/ogaji/Invaders-SDP-24592/pull/74) for [#72](https://github.com/ogaji/Invaders-SDP-24592/issues/72). Use the v1.0.0 launcher and game together. The launcher refuses test presets for older game JARs, which would otherwise ignore the arguments. Normal **Play** remains available.

## Start a focused test

1. Open the updated launcher and wait for the game to be ready.
2. Choose **Test / Debug...**. Select stage 5, 7 or 8, ship, difficulty, starting lives, prior-clear seed, upgrade tier and prepared item.
3. Choose **Start test**. The game opens at the selected stage through the ordinary Campaign path. With **Choose in game**, first pick an item on the normal loadout screen. The game window title says **TEST MODE**.
4. To repeat that setup or choose another, close the game and return to the launcher. A new Campaign started from the in-game menu begins at stage 1 within the same isolated test profile.
5. Choose ordinary **Play** to return to normal saved progress. Test choices are never saved as normal launch defaults.

| Preset | Default ship / difficulty | Lives | Initial prior clear | Initial upgrades |
| --- | --- | --- | --- | --- |
| Stage 5 | Standard / Normal | Maximum (7) | No | Hull, Engine, Reloader MAX |
| Stage 7 | Heavy Tank / Normal | 2 | Yes | All MAX |
| Stage 8 | Heavy Tank / Normal | 2 | Yes | All MAX |

Lives must fit the selected ship and Hull tier. Upgrade tier 0–3 applies to all three upgrades. Prepared items are None, Hyperfire, Cluster Grenade or **Choose in game**. The last option seeds three of every consumable supported by that game build and opens its normal loadout screen. In v1.0.0, select Heavy Tank + Choose in game to test a prepared Energy Shield. Purchases made in the test Shop use the ordinary catalog and save path.

For Stage 8 eligibility, launch **Stage 7** and check the actual lives at its completion: prior clear + at least two remaining lives should enter Stage 8; no prior clear or one remaining life should end the regular Campaign. Direct **Stage 8** entry is assisted setup and cannot prove the unlock condition. No invincibility, automatic boss defeat or bullet-speed override is applied.

## Saved state and repeat tests

Each distinct setup has a persistent directory under `<launcher data directory>/playtests/<setup>/`. The first launch seeds 1,000 Credits, access to all ships, the selected upgrade tier, three copies of the chosen consumable, and optionally the prior-clear achievement. These are **test fixtures**, not normal-play progress.

The same setup **reuses** its assets, records, achievements and settings on later launches. Credits and consumed items are not replenished; earned skins and achievements remain, so one-time rewards and restart persistence can be checked. If an item runs out, the game logs that the run has no prepared item; buy more from the test Shop. Actual prior-clear state and upgrade tiers can change as tests progress, and the game logs their current values at each Campaign start. The selected difficulty and starting stage/lives are applied again at launcher startup.

To repeat a truly fresh prior-clear or reward test, close the game and launcher, then move **only that setup's folder** out of `playtests` before launching it again. Keep a copy if its results are needed. Do not move the normal `saves` folder or the normal records profile. Missing or partially initialized test files cause an error instead of silently resetting progress.

Assets and legacy scores stay inside the test folder. Records use `records-achievements.properties` there, rather than the normal home-directory records file. Audio, Controls and difficulty preferences use a separate namespace keyed to that folder, including on Windows where Java preferences are stored in the registry. Moving a setup folder to a new path also gives it separate test settings.

## CLI

The graphical dialog is the usual entry point. For scripted checks, append these options to the platform launcher command:

```text
--offline --play --test-preset stage7 --test-ship tank --test-difficulty normal --test-lives 2 --test-cleared true --test-upgrades 3 --test-loadout none
```

`--test-preset` accepts `stage5`, `stage7` or `stage8`. `--test-lives` also accepts `max`; `--test-cleared` accepts `true` or `false`. `--test-loadout choose` opens the game's loadout selection. Test arguments require `--play` and cannot be combined with `--check-only`. Invalid or repeated test options are rejected before launch.

To try an unmerged source build with Java 17, build a development ZIP with a `main-` version so bootstrap keeps the bundled development launcher:

```powershell
.\gradlew.bat --no-daemon --console=plain distZip "-PreleaseVersion=main-playtest"
```

Extract `build/distributions/space-invaders-main-playtest.zip` and run its launcher with `--offline --data-dir <new test installation directory>`. Use a fresh installation directory for a development package so normal update selection does not choose an already installed release. The exact launcher/script varies by platform; see [LAUNCHER.md](LAUNCHER.md).

## Report evidence

The setup folder's `game.log` records the installed game version, SHA-256, requested setup and **actual** Campaign starting state. Include those values, tested platform, steps and result in the issue or PR requesting the test. [#63](https://github.com/ogaji/Invaders-SDP-24592/issues/63) is the completed v1.0.0 acceptance record; open a new issue for a newly found problem.

Separate assisted setup from ordinary completion results. For example: “Assisted Stage 7 setup, Normal, Tank, two starting lives, prior clear seeded, MAX upgrades, no prepared item. Finished with two lives and entered Stage 8.” This is an example format, not a recorded test result. Preserve earlier reports with their actual testers and versions. The [v1.0.0 acceptance record](RELEASE_1.0.0.md#acceptance-and-deployment-evidence) distinguishes historical reports, PM follow-up and final deployment checks.
