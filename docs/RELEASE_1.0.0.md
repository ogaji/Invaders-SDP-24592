# v1.0.0 release and architecture update

[v1.0.0](https://github.com/ogaji/Invaders-SDP-24592/releases/tag/v1.0.0) was published as the latest stable release on **7 December 2026 at 20:54 KST**. It uses `ff416b91ae210de605bea5c401ea62500641d347`, the same source accepted in **v1.0.0-rc1**. The RC1 tag and assets remain available.

This page records the final changes and closeout. The [V3 architecture page](https://github.com/ogaji/Invaders-SDP-24592/wiki/4%23-Currency-System-Architecture-and-Core-Code-Documentation-%2826%E2%80%9012%E2%80%905%2C-Writer%3A-Byambakhishig-Khishigjin%29) remains a **v0.5.1 snapshot** at `b7423cd4ea518921fc7e9f5da8f09b3df2b73f8a`; its code links and dated test results are not relabelled as v1.0.0 evidence.

## Changes since v0.5.1

| Area | Released change | Implementation and guide |
| --- | --- | --- |
| Campaign balance | Lower Speedster movement; wider Stage 5/7 Boss B spread gaps, longer attack intervals and warning; lower Stage 7 minion pressure. Projectile speed and Stage 8 eligibility are unchanged. | [PR #73](https://github.com/ogaji/Invaders-SDP-24592/pull/73), [balance comparison](CAMPAIGN_BALANCE.md) |
| Purchased Energy Shield | Heavy Tank can buy a shield for 25 Credits and bring it in the pre-run loadout. It lasts 15 seconds of active gameplay and consumes one inventory item only after successful use. | [Player guide](PLAYER_GUIDE.md#3-score-credits-shop-and-consumables) |
| Launcher Test / Debug | Explicit Stage 5/7/8 setups with configurable ship, difficulty, lives, prior-clear seed, upgrades and prepared item. Each setup keeps persistent assets, records and settings separate from normal play. | [PR #74](https://github.com/ogaji/Invaders-SDP-24592/pull/74), [test preset guide](PLAYTEST_DEBUG.md) |
| Builds shared before merge | Optional manual CI dispatch checks the selected PR revisions and publishes a seven-day development ZIP with checksums, build metadata and test instructions after the required jobs pass. | [PR #76](https://github.com/ogaji/Invaders-SDP-24592/pull/76), [test-build procedure](TEST_BUILDS.md) |

## Architecture additions

The ordinary Campaign, shop, reward and save services remain in use. Test presets add an explicit launch contract and isolated state around those services; the purchased Shield extends the existing consumable path. This is a focused addition to the V3 maps, not a replacement for their full component model.

### Launcher test-profile boundary

```mermaid
flowchart TD
    UI[Launcher Test / Debug] --> OPTIONS[PlaytestOptions validation]
    OPTIONS --> CHECK[GameRunner checks game protocol]
    CHECK --> PROFILE[PlaytestLaunch selects setup directory]
    PROFILE --> JVM[GameRunner starts game JVM]
    JVM --> SESSION[PlaytestSession validates profile]
    SESSION --> SEED[Seed once or reuse saved test state]
    SEED --> CAMPAIGN[Core starts ordinary Campaign path]
    CAMPAIGN --> TESTDATA[Isolated assets and records]
    SESSION --> PREFS[Separate Audio / Controls / difficulty preferences]
    NORMAL[Normal Play] --> NORMALDATA[Existing normal saves and preferences]
```

Solid arrows show validation, process launch, initialization or state access as labelled. The launcher checks the game's `Invaders-Playtest-Protocol` marker before an assisted launch. `PlaytestLaunch` selects `<launcher data directory>/playtests/<setup>/`; `GameRunner` starts the child JVM with that working directory and explicit options. `PlaytestSession` validates the setup, initializes the fixture once and routes records and Java Preferences to test-specific storage. Repeat launches reuse earned and consumed state. Ordinary Play does not use this profile.

Direct Stage 8 entry is assisted setup and cannot verify the normal unlock condition. For qualification checks, complete Stage 7 and observe the actual prior-clear state and remaining lives. Normal Play with only a custom `--data-dir` still uses ordinary home-directory records and Java Preferences; it is not equivalent to Test / Debug isolation.

Pinned v1.0.0 source: [PlaytestOptions](https://github.com/ogaji/Invaders-SDP-24592/blob/ff416b91ae210de605bea5c401ea62500641d347/shared/src/main/java/playtest/PlaytestOptions.java), [PlaytestLaunch](https://github.com/ogaji/Invaders-SDP-24592/blob/ff416b91ae210de605bea5c401ea62500641d347/launcher/src/main/java/launcher/PlaytestLaunch.java), [GameRunner](https://github.com/ogaji/Invaders-SDP-24592/blob/ff416b91ae210de605bea5c401ea62500641d347/launcher/src/main/java/launcher/GameRunner.java), [PlaytestSession](https://github.com/ogaji/Invaders-SDP-24592/blob/ff416b91ae210de605bea5c401ea62500641d347/src/engine/PlaytestSession.java), [Core](https://github.com/ogaji/Invaders-SDP-24592/blob/ff416b91ae210de605bea5c401ea62500641d347/src/engine/Core.java).

### Purchased Shield and balance

`ShopProducts` exposes Energy Shield as a 25-Credit consumable. `ConsumableType.ENERGY_SHIELD` connects the saved item ID to `ShieldItem` and permits only shield-capable Heavy Tank loadouts. Successful use follows the existing inventory/save path; rejected use does not deduct an item. `ShieldItem` supplies the 15-second effect, and the existing pause handling freezes its active timer. No new normal-save format is introduced by the purchase entry.

Pinned source: [ShopProducts](https://github.com/ogaji/Invaders-SDP-24592/blob/ff416b91ae210de605bea5c401ea62500641d347/src/shop/ShopProducts.java), [ConsumableType](https://github.com/ogaji/Invaders-SDP-24592/blob/ff416b91ae210de605bea5c401ea62500641d347/src/item/ConsumableType.java), [ShieldItem](https://github.com/ogaji/Invaders-SDP-24592/blob/ff416b91ae210de605bea5c401ea62500641d347/src/entity/item/ShieldItem.java). The [balance notes](CAMPAIGN_BALANCE.md) retain the old/new values and the distinction between baseline clear counts and later qualitative acceptance.

### Development-build delivery

The manual `ci.yml` sharing path validates a single PR head or the ancestry of every listed PR in a combined branch, runs the platform checks, then rechecks PR freshness before publication. The artifact identifies the exact revisions and run attempt. Its `main-<SHA>` version pins the bundled game and launcher; it does not imply that the change has merged. This delivery path creates neither a release tag nor a stable-channel update. [Workflow source](https://github.com/ogaji/Invaders-SDP-24592/blob/ff416b91ae210de605bea5c401ea62500641d347/.github/workflows/ci.yml) · [Packaging helper](https://github.com/ogaji/Invaders-SDP-24592/blob/ff416b91ae210de605bea5c401ea62500641d347/launcher/packaging/test_build.py).

## Acceptance and deployment evidence

| Evidence | What it establishes | Scope to preserve |
| --- | --- | --- |
| [Anukhishig's report](https://github.com/ogaji/Invaders-SDP-24592/issues/63#issuecomment-7434767213), [Khishigjin's report](https://github.com/ogaji/Invaders-SDP-24592/issues/63#issuecomment-7418166279), [Minkyung's follow-up](https://github.com/ogaji/Invaders-SDP-24592/issues/63#issuecomment-7434500576) | Historical support-team coverage and identified gaps. | Keep each original tester, platform, version and Pass / Fail / Not tested result. These are not three new v1.0.0 reports. |
| [RC1 PM follow-up](https://github.com/ogaji/Invaders-SDP-24592/issues/63#issuecomment-7479656009) | Published-binary checks, controlled gameplay/save/profile checks and a Stage 5 smoke session. | Headless muted checks do not prove audible sound or human difficulty. |
| [PM manual confirmation](https://github.com/ogaji/Invaders-SDP-24592/issues/63#issuecomment-7479760759) | Completes the earlier pending manual Campaign/boss, balance, audio/pause, HUD/menu, shop/save and return-to-normal-Play checks. | Delegated verification by SEYUN OH; no new per-ship clear-rate counts or additional OS-specific results are claimed. |
| [Dev Lead approval](https://github.com/ogaji/Invaders-SDP-24592/issues/63#issuecomment-7480925018) and [PM decision](https://github.com/ogaji/Invaders-SDP-24592/issues/63#issuecomment-7481085870) | Accept the recorded coverage and authorize v1.0.0 from the reviewed RC1 source. | Approval is distinct from publication and deployment verification. |
| [Release workflow](https://github.com/ogaji/Invaders-SDP-24592/actions/runs/47813920883) and [deployment closeout](https://github.com/ogaji/Invaders-SDP-24592/issues/63#issuecomment-7481306128) | All 10 jobs passed; all seven distributions matched their SHA-256 files. Windows native/full-ZIP paths and updates from v0.5.1 and RC1 passed the recorded checks. | Windows GUI title/menu launch and normal close are deployment smoke checks, not new full Campaign runs on every platform. Save-fixture preservation is distinct from gameplay save verification. |

The stable game JAR differs from RC1 only in its version manifest, according to the deployment comparison. Original v0.5.1 and RC1 launchers selected v1.0.0 on the stable channel, updated the launcher payload and game, and reopened offline while preserving isolated save fixtures, older cached versions and the original launcher files.

## Sprint 5 closeout

[Issue #63](https://github.com/ogaji/Invaders-SDP-24592/issues/63) closed on **7 December 2026 at 20:59 KST**. [SCRUM-56](https://hancode.atlassian.net/browse/SCRUM-56) is Done with all six acceptance items checked and the stable release evidence recorded. **Sprint 5 closed at 21:03 KST with all nine cards Done**: SCRUM-56, 58, 59, 60, 61, 62, 63, 64 and 65.

The planned **19:00 KST** target was not changed to the later completion time. The final release and sprint closure happened after that target. These are dated closeout facts, not a claim that future work or new reports cannot be opened.

## Install and use the release

- [Stable downloads](https://github.com/ogaji/Invaders-SDP-24592/releases/tag/v1.0.0): seven distribution files, each with a SHA-256 checksum.
- [Launcher guide](LAUNCHER.md): native packages include Java 17 and need an online first game installation; the full ZIP supports first-run offline play with Java 17 or later. **Include pre-releases** can stay off.
- [Player guide](PLAYER_GUIDE.md): normal Campaign, purchased Shield, skins, pause, records and saves.
- [Test / Debug guide](PLAYTEST_DEBUG.md): isolated assisted checks and repeat-profile behavior.

Earlier V3, v0.5.1 player and v0.4.0-rc1 launcher pages remain historical records. Current navigation should point here and to the current guides while keeping those original pages accessible.
