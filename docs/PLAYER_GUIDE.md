# Player Guide — Space Invaders v0.5.1

This guide covers the published HanCode v0.5.1 build. For the exact package list, see the [v0.5.1 release](https://github.com/ogaji/Invaders-SDP-24592/releases/tag/v0.5.1). For launcher installation, upgrades and recovery, see the [Launcher guide](LAUNCHER.md).

## 1. Download and start the game

1. Open the [v0.5.1 release page](https://github.com/ogaji/Invaders-SDP-24592/releases/tag/v0.5.1).
2. Download the native package matching your computer: Windows x64, macOS Apple Silicon, macOS Intel, or Linux x64.
3. Extract the Windows/Linux package or install the macOS app from its DMG, then start the launcher using the platform instructions on the release page.
4. The native package includes Java 17. Its first online launch downloads and installs the game. Wait until the launcher reports that the game is ready, then choose **Play**.

For first-run offline play, use the full game ZIP with Java 17 or later. If an existing bootstrap-enabled launcher is installed, reopen it while online and verify that the game version displayed is `0.5.1`. A v0.3.0 launcher needs a one-time replacement; keep the same data directory to retain existing saves.

## 2. Controls and sound

Use the game's **Controls** settings to view or change the configured movement, firing, item-slot and item-use keys. The item HUD shows the current item slots and their configured controls. The pause menu in Campaign also exposes **Audio** and **Controls** settings. Settings behavior is shared with the normal settings screens.

Check that music and sound effects are audible and that the HUD remains readable while gameplay notices appear. Controls and audio are configurable; do not assume that every installation uses the same key bindings.

## 3. Score, Credits, shop and consumables

- **Score** and **Credits** are separate values. Credits are the in-game currency used by the Shop.
- Earn Credits through enemy defeats and Campaign stage rewards. The HUD shows the Credit balance and pending reward information where applicable.
- In the Shop, check the cost before purchasing. Purchases and unlocks update the player's asset state; consumables also have an inventory quantity.
- Equip or bring purchased items as appropriate, then use the assigned item control during a run. The inventory quantity should decrease when a consumable is used.
- Permanent purchases, unlocks, Credit balance and consumable quantities are saved so they can be restored after restarting the game.

For the more detailed feature-by-feature explanation, see the [Currency System Usage and Execution Guide](https://github.com/ogaji/Invaders-SDP-24592/wiki/Currency-System-Feature%E2%80%90by%E2%80%90Feature-Usage-and-Execution-Guide-(26%E2%80%9011%E2%80%9014,-Writer:-Yeo-minkyung)).

## 4. Ships and shared skins

A skin theme has an ownership state and a compatibility list. A theme can be owned once and used on each compatible ship; not every theme is compatible with every hull. The equipped skin selection is stored separately for each ship, so you can choose different skins for different ships. Skin choice is cosmetic and does not change gameplay statistics.

The game stores the per-ship selections with the player asset data. After changing skins, restart the game and check that each ship still has its intended selection.

## 5. Campaign progression and Stage 8

The first completed Campaign clear ends with the regular Campaign at Stage 7 and is recorded in the player's profile. On a later Campaign attempt, clearing Stage 7 with at least two lives can open the Stage 8 boss branch. If the previous-clear or remaining-life conditions are not met, the regular Campaign ends normally.

The Stage 8 boss has a base reward of 15 Credits. Its first defeat records the **Final Boss Down** achievement and unlocks the **Dreadnought** skin. The one-time achievement reward is not granted again on repeat defeats.

## 6. Pause, settings and Give Up (v0.5.1)

During an active Campaign stage, press `Esc` to open the pause menu. Pause is not available during the stage countdown, after the stage finishes, or in custom-level sessions.

The pause menu provides:

- **Resume** — return to the same Campaign stage.
- **Settings** — adjust Audio or Controls, then return to the pause menu. Gameplay difficulty is not exposed as a mid-run pause setting.
- **Give Up** — open a confirmation prompt. The default choice is Cancel.

While paused, world updates, music progression, active-run time and timed effects/cooldowns are suspended. When you resume, the remaining effect and cooldown durations continue rather than expiring while the pause menu is open.

Choosing **Cancel** keeps the same run and lets you resume. Confirming **Give Up** abandons the current run and returns to the main menu; it does not route through the Score screen or award a remaining-life completion bonus. Credits already earned and consumed-item settlement for that stage are retained according to the game's settlement rules.

## 7. Saved data and recovery

Player assets (Credits, unlocks, consumable quantities and equipped skins) are saved separately from profile history (completed-run records and achievements). The current save loader accepts older asset saves that do not yet contain per-ship equipped-skin selections.

If the Hangar reports **Save failed. Press R to retry**, press `R` to retry the pending asset save. Do not delete or overwrite your data directory when updating the launcher; the release upgrade instructions specifically advise reusing the existing data directory.

## 8. Help and technical documentation

- [v0.5.1 release and packages](https://github.com/ogaji/Invaders-SDP-24592/releases/tag/v0.5.1)
- [Launcher installation and updates](LAUNCHER.md)
- [Build and testing instructions](BUILDING.md)
- [V3 architecture snapshot and feature diagrams](https://github.com/ogaji/Invaders-SDP-24592/wiki/4%23-Currency-System-Architecture-and-Core-Code-Documentation-(26%E2%80%9012%E2%80%905,-Writer:-Byambakhishig-Khishigjin))
- [QA and release acceptance tracking — Issue #63](https://github.com/ogaji/Invaders-SDP-24592/issues/63)

## Development changes after v0.5.1

In builds containing #71, Speedster moves slightly slower (base 3; Engine MAX 6) with the same firing rate. Stages 5 and 7 have wider low-health boss spread gaps and longer attack intervals, and stage 7 minions move and shoot less rapidly.

Heavy Tank can buy an **Energy Shield** for **25 Credits** and equip it before a Campaign run. It lasts 15 seconds after activation and is consumed only when successfully used. The shield loadout is available only for Heavy Tank. The existing capped bonus life on entry to stages 3 and 6 is unchanged. See the [balance notes](CAMPAIGN_BALANCE.md) for the proposed values and follow-up playtest requirements.
