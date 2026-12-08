# Space Invaders — HanCode

> Software Development Practices (CSE2024) · 2026-2 · Section 24592

HanCode's second-half project extends the Java [Space Invaders](https://en.wikipedia.org/wiki/Space_Invaders) game with a currency, shop, item, ship-skin, progression, save-data, and launcher system. The team develops against a shared repository using reviewed pull requests and the [HanCode Git Workflow](docs/HanCode_Git_Workflow.md).

## Download and install — v1.0.0

**[Download Space Invaders v1.0.0](https://github.com/ogaji/Invaders-SDP-24592/releases/tag/v1.0.0)** — the stable release published on 7 December 2026. Choose the package for your operating system:

| Platform | Package | First launch |
| --- | --- | --- |
| Windows x64 | [Windows native ZIP](https://github.com/ogaji/Invaders-SDP-24592/releases/download/v1.0.0/space-invaders-launcher-1.0.0-windows-x64.zip) | Extract it and open `InvadersLauncher/InvadersLauncher.exe`. |
| macOS Apple Silicon | [Apple Silicon DMG](https://github.com/ogaji/Invaders-SDP-24592/releases/download/v1.0.0/space-invaders-launcher-1.0.0-macos-arm64.dmg) | Open the DMG, copy `InvadersLauncher.app` to Applications, then open it. |
| macOS Intel | [Intel DMG](https://github.com/ogaji/Invaders-SDP-24592/releases/download/v1.0.0/space-invaders-launcher-1.0.0-macos-x64.dmg) | Open the DMG, copy `InvadersLauncher.app` to Applications, then open it. |
| Linux x64 | [Linux native archive](https://github.com/ogaji/Invaders-SDP-24592/releases/download/v1.0.0/space-invaders-launcher-1.0.0-linux-x64.tar.gz) | Extract it and run `InvadersLauncher/bin/InvadersLauncher`. |

Native packages include Java 17 and download/install the game during their first online run. For first-run offline play, use the [full game ZIP](https://github.com/ogaji/Invaders-SDP-24592/releases/download/v1.0.0/space-invaders-1.0.0.zip) with Java 17 or later. If you already have a bootstrap-enabled launcher, close both the game and launcher, then reopen online with **Include pre-releases** off and confirm that it shows game version `1.0.0`. An old v0.3.0 launcher requires a one-time replacement; reuse the same data directory to retain existing saves. See the [current launcher and update guide](docs/LAUNCHER.md) for details. Native packages are unsigned, and macOS packages are not notarized; see the [release process notes](docs/RELEASING.md).

## What HanCode added in the second half

- **Launcher and distribution:** an independently running launcher/bootstrap update path, verified game downloads, and native packages for Windows x64, macOS Intel, macOS Apple Silicon, and Linux x64.
- **Credits and shop:** a persistent Credit balance, gameplay/stage rewards, purchase validation, permanent unlocks, and consumable inventory.
- **Items and controls:** item drops and pickups, immediate and timed effects, configurable item controls, and HUD feedback.
- **Ship skins:** shared theme ownership across compatible hulls, separate equipped-skin selections per ship, and persistence of those selections.
- **Campaign progression and rewards:** a later eligible Campaign run can open the Stage 8 boss; the first Stage 8 boss defeat grants the `Final Boss Down` achievement and Dreadnought skin.
- **Pause and run settlement:** introduced in v0.5.1, an active-Campaign pause menu with Resume, Audio/Controls settings, and Give Up. World and timed-effect clocks stop while paused; confirming Give Up abandons the run instead of routing through ScoreScreen.

The separate launcher/game process boundary already existed in V2. Since V2, the v0.5.1 baseline adds a bootstrap-driven launcher self-update and recovery flow. The new Bootstrap downloads and verifies launcher payloads, checks startup, and falls back to a verified candidate before the launcher handles game updates. The release also adds native packages for Windows, macOS Intel, macOS Apple Silicon, and Linux. See the V3 architecture snapshot for the updated implementation and source map. The game-side changes and their relationships are documented in the [V3 architecture snapshot](https://github.com/ogaji/Invaders-SDP-24592/wiki/4%23-Currency-System-Architecture-and-Core-Code-Documentation-(26%E2%80%9012%E2%80%905,-Writer:-Byambakhishig-Khishigjin)).

The v1.0.0 release adds late-Campaign balance adjustments, a purchasable Heavy Tank Energy Shield, isolated launcher Test / Debug presets, and optional CI-verified builds for testing before merge. See the [v1.0.0 release, architecture changes and acceptance record](docs/RELEASE_1.0.0.md).

## Quick links

| Need | Resource |
| --- | --- |
| Install, update, migrate an older launcher | [Launcher guide](docs/LAUNCHER.md) |
| Play, Credits, items, skins, Campaign, pause | [Player guide](docs/PLAYER_GUIDE.md) |
| Build, run, tests, Gradle tasks | [Build and testing](docs/BUILDING.md) |
| Package and publish releases | [Release process](docs/RELEASING.md) |
| v1.0.0 changes, architecture additions and release evidence | [Release closeout](docs/RELEASE_1.0.0.md) |
| Late-Campaign tuning and Energy Shield | [Balance notes](docs/CAMPAIGN_BALANCE.md) |
| Targeted stage checks with isolated saves | [Test / Debug guide](docs/PLAYTEST_DEBUG.md) |
| Share a checked build before merge | [Test-build procedure](docs/TEST_BUILDS.md) |
| Historical architecture baseline (v0.5.1) | [V3 — v0.5.1 architecture](https://github.com/ogaji/Invaders-SDP-24592/wiki/4%23-Currency-System-Architecture-and-Core-Code-Documentation-(26%E2%80%9012%E2%80%905,-Writer:-Byambakhishig-Khishigjin)) |
| Historical architecture baseline | [V2 — 29 November 2026](https://github.com/ogaji/Invaders-SDP-24592/wiki/3%23-Currency-System-Architecture-and-Core-Code-Documentation-(26%E2%80%9011%E2%80%9029,-Writer:-Yeo-minkyung)) |
| Historical currency guide (14 November 2026) | [Currency System — Feature-by-Feature Usage and Execution Guide](https://github.com/ogaji/Invaders-SDP-24592/wiki/Currency-System-Feature%E2%80%90by%E2%80%90Feature-Usage-and-Execution-Guide-(26%E2%80%9011%E2%80%9014,-Writer:-Yeo-minkyung)) |
| Team workflow | [HanCode Git Workflow](docs/HanCode_Git_Workflow.md) |
| Wiki index and dated records | [Wiki Home](https://github.com/ogaji/Invaders-SDP-24592/wiki) |
| QA and release acceptance | [Issue #63](https://github.com/ogaji/Invaders-SDP-24592/issues/63) · [SCRUM-56](https://hancode.atlassian.net/browse/SCRUM-56) |
| Architecture diagram coordination | [SCRUM-60](https://hancode.atlassian.net/browse/SCRUM-60) |

## Architecture overview

This compact map summarizes the v0.5.1 V3 baseline. The [v1.0.0 update](docs/RELEASE_1.0.0.md#architecture-additions) describes the later Test / Debug boundary and purchased Shield path; the detailed code map, class diagrams, feature flows, and revision-pinned source links are maintained in the [V3 Wiki page](https://github.com/ogaji/Invaders-SDP-24592/wiki/4%23-Currency-System-Architecture-and-Core-Code-Documentation-(26%E2%80%9012%E2%80%905,-Writer:-Byambakhishig-Khishigjin)).

```mermaid
flowchart TB
    subgraph DIST[Distribution and startup]
        PKG[Native package]
        LAUNCHER[Launcher and bootstrap]
        UPDATER[Updater and installation]
        RUNNER[GameRunner]
        PKG --> LAUNCHER
        LAUNCHER -->|checks and installs updates| UPDATER
        LAUNCHER -->|launch request| RUNNER
    end

    RUNNER -->|starts child JVM process| CORE[Core]

    subgraph GAME[Game process]
        CORE -->|routes screens| SCREENS[Frame and screens]
        SCREENS --> GAME_SCREEN[GameScreen]
        SCREENS --> SHOP_SCREEN[ShopScreen]
        SCREENS --> HANGAR[HangarScreen]
        GAME_SCREEN --> COMBAT[Combat and BossManager]
        COMBAT --> ITEM_MANAGER[ItemManager]
        ITEM_MANAGER --> ITEM_APPLIER[ItemApplier]
        ITEM_APPLIER --> BUFFS[BuffManager]
        GAME_SCREEN -.->|publishes defeat events| EVENTS[GameplayEventPublisher]
        GAME_SCREEN --> PAUSE[PauseMenu]
        PAUSE --> SETTINGS[Shared Audio and Controls controllers]
        SHOP_SCREEN --> SHOP[ShopController]
        HANGAR --> SHOP
    end

    subgraph DATA[Rewards, records and persistence]
        EVENTS -.->|event subscribers| CAMPAIGN_REWARDS[CampaignRewards]
        CAMPAIGN_REWARDS --> REWARD_SYSTEM[RewardSystem]
        REWARD_SYSTEM --> ASSETS[PlayerAssets]
        EVENTS -.->|event subscribers| RECORDS[RecordsService]
        RECORDS --> PROFILE[ProfileStore]
        SHOP --> ASSETS
        ASSETS --> SNAPSHOT[PlayerAssetsState]
        SNAPSHOT --> FILES[FileManager]
    end
```

**Diagram key:** solid arrows show calls, screen routing, process launch, or data movement as labelled; dotted arrows show event publication/subscription. For the full diagrams and pinned source paths, open these V3 sections:

- [Overview code map](https://github.com/ogaji/Invaders-SDP-24592/wiki/4%23-Currency-System-Architecture-and-Core-Code-Documentation-(26%E2%80%9012%E2%80%905,-Writer:-Byambakhishig-Khishigjin)#3-v3-overview-code-map)
- [Startup, update and launch flow](https://github.com/ogaji/Invaders-SDP-24592/wiki/4%23-Currency-System-Architecture-and-Core-Code-Documentation-(26%E2%80%9012%E2%80%905,-Writer:-Byambakhishig-Khishigjin)#4-startup-update-and-launch-flow)
- [Startup class relationships](https://github.com/ogaji/Invaders-SDP-24592/wiki/4%23-Currency-System-Architecture-and-Core-Code-Documentation-(26%E2%80%9012%E2%80%905,-Writer:-Byambakhishig-Khishigjin)#42-startup-class-relationship)
- [Combat and item handling](https://github.com/ogaji/Invaders-SDP-24592/wiki/4%23-Currency-System-Architecture-and-Core-Code-Documentation-(26%E2%80%9012%E2%80%905,-Writer:-Byambakhishig-Khishigjin)#5-combat-and-item-handling)
- [Rewards, Stage 8 and saved data](https://github.com/ogaji/Invaders-SDP-24592/wiki/4%23-Currency-System-Architecture-and-Core-Code-Documentation-(26%E2%80%9012%E2%80%905,-Writer:-Byambakhishig-Khishigjin)#6-rewards-stage-8-and-saved-data)
- [Rewards and persistence class relationships](https://github.com/ogaji/Invaders-SDP-24592/wiki/4%23-Currency-System-Architecture-and-Core-Code-Documentation-(26%E2%80%9012%E2%80%905,-Writer:-Byambakhishig-Khishigjin)#64-focused-class-relationships)
- [Campaign pause, resume, settings and Give Up](https://github.com/ogaji/Invaders-SDP-24592/wiki/4%23-Currency-System-Architecture-and-Core-Code-Documentation-(26%E2%80%9012%E2%80%905,-Writer:-Byambakhishig-Khishigjin)#7-campaign-pause-resume-settings-and-give-up)
- [Pause and settings class relationships](https://github.com/ogaji/Invaders-SDP-24592/wiki/4%23-Currency-System-Architecture-and-Core-Code-Documentation-(26%E2%80%9012%E2%80%905,-Writer:-Byambakhishig-Khishigjin)#74-focused-class-relationships)
- [Revision-pinned source map](https://github.com/ogaji/Invaders-SDP-24592/wiki/4%23-Currency-System-Architecture-and-Core-Code-Documentation-(26%E2%80%9012%E2%80%905,-Writer:-Byambakhishig-Khishigjin)#12-revision-pinned-source-map)

## QA and release status

The stable release is **v1.0.0**, published on **7 December 2026 at 20:54 KST**. [Issue #63](https://github.com/ogaji/Invaders-SDP-24592/issues/63) is closed and [SCRUM-56](https://hancode.atlassian.net/browse/SCRUM-56) is Done. Sprint 5 closed at **21:03 KST** with all nine cards Done; its original 19:00 KST target remains part of the schedule history.

The [Dev Lead approval](https://github.com/ogaji/Invaders-SDP-24592/issues/63#issuecomment-7480925018), [PM release decision](https://github.com/ogaji/Invaders-SDP-24592/issues/63#issuecomment-7481085870) and [deployment verification](https://github.com/ogaji/Invaders-SDP-24592/issues/63#issuecomment-7481306128) complete acceptance. Original reports retain their actual testers, versions and limits; delegated RC1 verification is attributed to the PM. See the [evidence map](docs/RELEASE_1.0.0.md#acceptance-and-deployment-evidence) for the distinction between manual playtests, automated checks and deployment smoke checks.

## Wiki, development history and first-half archive

- [Wiki Home — current guidance and dated records](https://github.com/ogaji/Invaders-SDP-24592/wiki)
- [Development Progress and Change Log](https://github.com/ogaji/Invaders-SDP-24592/wiki#development-progress-and-change-log)
- [First-half team requirements archive](archive/docs/teams/)

The Wiki preserves dated records and their original authors. Current v1.0.0 install/build/player guidance is linked separately from historical launcher and architecture snapshots. See [V2 (29 Nov 2026)](https://github.com/ogaji/Invaders-SDP-24592/wiki/3%23-Currency-System-Architecture-and-Core-Code-Documentation-(26%E2%80%9011%E2%80%9029,-Writer:-Yeo-minkyung)) for the preserved previous architecture snapshot.

## Teams and project requirements

This is the HanCode team repository for the second half of the course. In the first half, each course team registered below and wrote a requirements document. Those documents remain archived in [`archive/docs/teams/`](archive/docs/teams/).

| No. | Name | Members | Requirements |
| ---: | --- | --- | --- |
| 0 | [Instructors](archive/docs/teams/Instructors.md) | [Scott Uk-Jin Lee](https://github.com/scottukjinlee), [Seungho Kim](https://github.com/oh-gnues), [Elkarmy Salma](https://github.com/salma5-cpu), [Eric Zhang](https://github.com/Eric-Zhang37) | [Course guidance](archive/docs/teams/Instructors.md#responsibilities) |
| 1 | [Frenchies](https://github.com/greg-hue/Invaders-SDP-24592.git) | [Grégoire NOGIER](https://github.com/greg-hue), [Eloi GAILLARD](https://github.com/eloi-kgg), [Samuel KUTCHUKIAN](https://github.com/SamZTU), [Alexis BIHOUR](https://github.com/Alex0xB), [Arthur NEVANT](https://github.com/Arthurnev), [Loane GOSSELIN](https://github.com/Loanegosselin), [Lyanh RENKIN](https://github.com/renlahh), [Evangeline VUCHOT](https://github.com/EvangelineVuchot), [Chiara BICHON](https://github.com/Lawsiel) | [Frenchies requirements](archive/docs/teams/Frenchies.md) |
| 2 | [HanCode](https://github.com/HyunseungJe/Invaders-SDP-24592) | [Seyun Oh](https://github.com/ogaji), [Khuvituguldur](https://github.com/tuugy-rvn), [Isaac de Jesus Rojas Torres](https://github.com/isaacrt54), [Joshua Hernández Ruiz](https://github.com/Jperf0), [Anukhishig](https://github.com/Anukhishig), [Byambakhishig Khishigjin](https://github.com/hishigjinb-svg), [Hyunseung Je](https://github.com/HyunseungJe), [Minkyung Yeo](https://github.com/yeominkyung) | [HanCode Currency System requirements](archive/docs/teams/HanCode.md#2-team-requirements) |
| 3 | [Octopus](https://github.com/331leoUniv/Invaders-SDP-24592) | [Donghyun Kim](https://github.com/331leo), [Donghyeok Kang](https://github.com/hye6k), [Doyu Lee](https://github.com/ddy105), [Sehwan Cheon](https://github.com/iamsehwan), [Hanheum Lee](https://github.com/snowinsummer1), [Seongmin Lee](https://github.com/LetsCubeSpin), [Seongmin Lee](https://github.com/coldfarmer10), [KyungJun Park](https://github.com/rudwnssla123-ux), [Hyunjin Hwang](https://github.com/taeyanggye88-sys) | [Octopus requirements](archive/docs/teams/Octopus.md#team-requirements) |
| 4 | [Best French](https://github.com/leoenaux/Invaders-SDP-24592/tree/main) | [Matheo SUHR](https://github.com/Matheo92i), [Brieuc VIOUGEAT](https://github.com/BrieucVio), [Clarisse Majourau](https://github.com/clarissemajourau), [Raphaelle Amar](https://github.com/Raphaelle94), [Inès Safir](https://github.com/ines-saphir), [Manel Belfedhal](https://github.com/belfedhal-manel), [Aurele Ouary](https://github.com/aureleouaryPro), [Leo_Enaux](https://github.com/leoenaux) | [Best French requirements](archive/docs/teams/Best-French.md) |
| 5 | [The Diversity Hires](https://github.com/AymericGe/The-Diversity-Hires) | [Aymeric Geron](https://github.com/AymericGe), [Junlin Chan](https://github.com/jiyurin), [Helena Ding](https://github.com/helena-ding), [ZHUMAKHMETOV MIKHAIL](https://github.com/mdsn13), [Oluwadamilola Tinubu](https://github.com/DamiT123), [Liya Aklil](https://github.com/aklil24), [Zhang ZEWEI](https://github.com/qingjiu-hash) | [Diversity Hires requirements](archive/docs/teams/the-diversity-hires.md) |
| 6 | [Chanyoung](https://github.com/nnnrc/Invaders-SDP-24592) | [Chanyoung Lee](https://github.com/leechanyoung0710), [Hyeonmin Jeon](https://github.com/oihsie), [Sihoon Kim](https://github.com/nnnrc), [Jaesung Yoo](https://github.com/jaesung-rtp), [Jisuk Byeon](https://github.com/jisuk24), [Taesu Park](https://github.com/ptsoo0602-dev), [Eunji Park](https://github.com/ej040320), [Lana MANGIN](https://github.com/LanaMANGIN), [Chloe DESCAMPS](https://github.com/DescampsC) | [Chanyoung requirements](archive/docs/teams/chanyoung.md) |
| 7 | [Chinese can fly](https://github.com/clover0409/Invaders-SDP-24592) | [Chen Huiqing](https://github.com/clover0409), [Wei Junjie](https://github.com/arjen12138), [Tan Zhaokun](https://github.com/wrxtzk), [Sun Chendi](https://github.com/sunchendi), [He Hanjun](https://github.com/Godovo666), [Xu Linhao](https://github.com/woshi777), [Yang Tianshi](https://github.com/MiooYoung) | [Chinese can fly requirements](archive/docs/teams/Chinese_can_fly.md#2-team-requirements) |
| 8 | [Friends](https://github.com/Choi-kwan-u/Invaders-SDP-24592) | [Kim Doyoon](https://github.com/kdymong064-design), [Choi Kwanwoo](https://github.com/choi-kwan-u), [Kim Minhyeong](https://github.com/love4kmh1023), [Kim Jiwoo](https://github.com/konjiwoo), [Lee Chaehyeon](https://github.com/chaechae44), [Son Donghyeon](https://github.com/vepormilk), [Lee Seungwoo](https://github.com/zis1089-sudo), [Eom Jeongin](https://github.com/jungini1123), [Lee Yunhwan](https://github.com/YH1031) | [Friends requirements](archive/docs/teams/friends.md) |
| 9 | [KimchiBaguette](https://github.com/YitWub/KimchiBaguette) | [Julie Znaor](https://github.com/JulieZnaor), [Felicie Pene](https://github.com/feliciepene), [Lena Matejic](https://github.com/Lenamtj), [BRAMI Édouard](https://github.com/EdouardBrami), [Yongwon Kim](https://github.com/YitWub), [Chaemin Oh](https://github.com/Littlecocoa), [Jiye Kwon](https://github.com/kwon-jiye), [Yoon-ah Ji](https://github.com/jiyoonah), [Junah noh](https://github.com/noh1216) | [KimchiBaguette requirements](archive/docs/teams/KimchiBaguette.md) |

## Screenshots

The images below are retained as **original upstream/reference screenshots** from the starter game. They are not screenshots of the v1.0.0 HanCode release.

| Original title screen | Original gameplay screen | Original score screen |
| :---: | :---: | :---: |
| ![Original Space Invaders title screen](https://user-images.githubusercontent.com/69495129/136980139-7ad6adab-3f11-4711-b0a6-341080aa3361.png) | ![Original Space Invaders gameplay screen](https://user-images.githubusercontent.com/69495129/136980236-c5d9ef85-f09a-47a7-b9d9-948f7b624002.png) | ![Original Space Invaders score screen](https://user-images.githubusercontent.com/69495129/136980681-93dcadaf-08cb-48d8-90c9-68c651a115c9.png) |

For current launcher guidance and v1.0.0 behavior, use the [launcher guide](docs/LAUNCHER.md), [player guide](docs/PLAYER_GUIDE.md), and [v1.0.0 release](https://github.com/ogaji/Invaders-SDP-24592/releases/tag/v1.0.0).

## Build and development

Use JDK 17, 21, or 25; the project compiles for Java 17 and uses the included Gradle 9.8.2 Wrapper. From the repository root:

```powershell
# Windows PowerShell
.\gradlew.bat clean build
.\gradlew.bat run
```

```bash
# macOS / Linux
sh ./gradlew clean build
sh ./gradlew run
```

For IntelliJ setup, test tasks, CI details, and packaging, see [Building and testing](docs/BUILDING.md) and [Releasing the game](docs/RELEASING.md).

## Attribution and licensing

This course project is based on [RobertoIA/Invaders](https://github.com/RobertoIA/Invaders). The project maintainer confirmed obtaining redistribution permission for this project on 2026-11-24. The upstream repository does not declare a general open-source license, and this permission does not establish one for the upstream code or third-party assets. Preserve the applicable attribution and license notices when distributing builds.

The bundled `res/font.ttf` is **Space Invaders** by [kylemaoin](https://fontstruct.com/fontstructions/show/282751/space_invaders_9) (© 2010), shared under [Creative Commons Attribution-ShareAlike 3.0](https://creativecommons.org/licenses/by-sa/3.0/). It came from the [official FontStruct download](https://fontstruct.com/fontstructions/download/282751); its font data is unchanged, and its filename was changed from `space-invaders.ttf` to `font.ttf` to match the game's resource lookup. The accompanying [license](res/font-license/license.txt) and [readme](res/font-license/readme.txt) are included as required by that download. This license applies to the font, not to the upstream game code or other assets.

The independent Java launcher includes [Gson](https://github.com/google/gson), licensed under Apache License 2.0. Its license is retained in the launcher JAR. See [Launcher](docs/LAUNCHER.md) for installation and updates.
