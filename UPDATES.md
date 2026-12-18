# UPDATES.md — Project Activity & Changelog

This document tracks detailed progress logs, milestone summaries, and architectural evolution for `EchoesofEverspring`. High-level repository navigation and identity remain in [`README.md`](README.md) to keep its word count concise.

---

## Update Log
### [2026-12-17] Rename tentativeRPG to EchoesofEverspring

- Branch `feature/merge-support-mods`. The project was called `tentativeRPG` until this entry. Every older mention below was rewritten to the new names.
- **Names.** Gradle project and GitHub repository `tentativeRPG` → `EchoesofEverspring`. The JAR is now `EchoesofEverspring-0.1.0.jar`. Mod ID and resource namespace `tentativerpg` → `echoesofeverspring`. Java package `dev.tentativerpg` → `dev.echoesofeverspring`, and the main class `TentativeRpg` → `EchoesOfEverspring`. The display name is now "Echoes of Everspring".
- **Unchanged.** The `voidworld`, `minecraftfx`, `rpgtestingnpc`, `everspring_skills` and `everspring_gui` namespaces stay as they were, along with the `tooltiprpg` item key, every block, item, attachment and particle ID, and the config file names.
- **Saves.** No registry entry, attachment or config used the `tentativerpg` namespace; its data folders held only placeholders and the GameTest structure. The only change a world sees is the mod list in `level.dat`. Loading an old world logs `tentativerpg (version 0.1.0 -> MISSING)` once and otherwise loads normally. Packets (`play_effect`, dialogue `page` and `choice`) and the `/fx` suggestion provider now use `echoesofeverspring:`. A server and its clients must both run the renamed JAR.
- **Checks run.**
  - `gradlew clean build` succeeded. All 106 unit tests passed, with the same count in every suite as before the rename, and 21 mods were verified.
  - The JAR's file list is identical once the old names are mapped to the new ones. The only difference is one empty folder entry that is no longer included.
  - `runGameTestServer` passed all 3 GameTests.
  - `runServer` reached `Done` on the dev server world last saved under `tentativerpg`, and the Void dimension loaded. The server was then force-stopped.
  - The client was not launched.
### [2026-11-16] One dependency lock and a mod integration standard

- Branch `feature/merge-support-mods`, uncommitted, on top of the 2026-11-14 merge. [Decision 0004](docs/decisions/0004-mod-integration-standard.md) is proposed, not accepted.
- **One lock.** [`mods.lock.json`](mods.lock.json) now declares all 21 third-party mods, the five dependency groups, the six merged modules, every resource namespace and the pinned platform. It replaces seven inline pins in `build.gradle` and `docs/development/skill-dependencies.lock.json`, which is removed; the link in the 2026-11-08 entry below now points to the new lock. FTB Library, FTB Teams and Architectury, which arrive through FTB Quests' POM, are pinned for the first time.
- **Sourced values.** Mod IDs, license strings and required dependencies were read from each JAR's own `neoforge.mods.toml`. The SHA-512 of all 17 Modrinth files matched the Modrinth API. The four Maven files (FTB Quests, FTB Library, FTB Teams, Architectury) are hashed from the resolved files only.
- **Build.** [`gradle/mod-lock.gradle`](gradle/mod-lock.gradle) resolves every mod from the lock. `gradlew verifyModLock` is part of `check` and fails on an unpinned or altered mod JAR, including a file staged under `run/skill-dependencies`. `gradlew modLockReport` prints what each resolved JAR declares. The `compileClasspath`, `runtimeClasspath` and `clientMods` dependency reports are identical to before the change. The `skillMods` report cannot show this, because it does not list staged file dependencies; that stack is covered by the hash check and by the GameTest run loading it.
- **Enforcement.** `ModLockTest` adds eight unit tests that compare the lock with `neoforge.mods.toml`, the Gradle files, every import line, the client boundary, package and namespace ownership, and third-party mixins. Seven of the eight tests and both failure paths of `verifyModLock` were made to fail on purpose with one violation each, then everything was restored. `lockEntriesAreComplete`, the namespace comparison, the undeclared-bridge branch and the unknown-import branch were not exercised that way.
- **Standard.** [The mod integration standard](docs/development/MOD_INTEGRATION.md) gives one checklist for adding a third-party mod and one for merging a sandbox mod. AGENTS.md §0 and §4, CLAUDE.md, CONTRIBUTING.md, the PR template and a new agent skill, `.agents/skills/everspring-mod-integration`, point to it.
- **Findings recorded, not changed.** Curios is required by no locked mod. Spell Power's license differs between Modrinth (LGPL-3.0-only) and its JAR (GPL-3.0), like Lodestone's. Skill Tree (RPG Series) lists Ranged Weapon API as required on Modrinth but not in its JAR. Third-party imports sit in `npc/`, `fx/`, `client/fx/`, `client/mixin/` and `skills/`, not `compat/`. Decision 0004 lists these with the other deviations and open questions.
- **Docs.** Guides that still said no build, test suite, MDK or decision record existed now describe the current state. `.gitignore` covers `bin/` and `.eclipse/`.
- **Checks run.** `gradlew build` succeeded with 106 unit tests passing and 21 mods verified. `gradlew runGameTestServer` passed all 3 GameTests in each of two runs. The dedicated server and the client were not launched again. See the dated rows in the [compatibility matrix](docs/COMPATIBILITY_MATRIX.md).
- No Java under `src/main` changed. No mod ID, namespace, packet, attachment, version range or run task changed.
### [2026-11-14] Fold the Void, MinecraftFx and GUI skin into the JAR

- Branch `feature/merge-support-mods`, uncommitted at the time of writing. [Decision 0003](docs/decisions/0003-support-mod-consolidation.md) is proposed, not accepted.
- **The Void.** Ported the `voidworld:the_void` dimension, the invisible `voidworld:void_floor` block, `/voidworld enter|leave`, the saved return point and the client sky, water, fog and lightmap. The screenshot harness stayed behind.
- **MinecraftFx.** Ported the 306-effect library with its sounds, the `/fx` command and the server API `MinecraftFx.play`. Lodestone 1.8.2 is a new required dependency on both sides. The effect packet is now `echoesofeverspring:play_effect`.
- **GUI skin.** Ported the Spring/Abyss container, recipe-book and HUD skins, the theme API, the title-screen art and the FancyMenu layout. This replaces the rose-corner `ContainerThemes`; its rose PNGs moved to `art/textures/gui/rose-corners/`. FancyMenu 3.9.14 is a new required client dependency, with Melody and Konkrete. No code calls the theme API yet, so every session shows Spring.
- **Already merged.** RPGtestingNPC, the tooltips-only module and EverspringSkillTree were compared file by file. Each source was equal to or older than this repository, so nothing was ported again. `tooltipRPGtesting/experimental-items` was left out on purpose.
- Content keeps the `voidworld`, `minecraftfx` and `everspring_gui` namespaces. The six standalone mod IDs are declared incompatible. See the [support-mod guide](docs/development/SUPPORT_MODS.md) and the [Void rendering contract](docs/development/VOID_RENDERING.md).
- Unit tests now run inside FML with the skill stack staged for the test launcher. 98 tests passed, up from 2. The dedicated dev server reached `Done` and logged the Void as loaded. The dev client reached the title screen with every mod loaded, 306 of 306 effects and FancyMenu's title layer registered.
- Open: one of seven GameTest runs failed when Pufferfish's Skills rejected its own `puffish_skills:attribute` reward while loading the Everspring pack; it did not recur and its cause is unknown. Joining a world in the client was not verified: a copied save stopped at Minecraft's backup confirmation, which the new dimension triggers once. No effect, Void scene or themed screen was looked at in this merged build. Lodestone's license statement is inconsistent between its pages and its JAR.
### [2026-11-09] Fix the RPG Series melee-skill crash

- Pinned Spell Engine 1.9.8 for Minecraft 1.21.1 on NeoForge. The release fixes [upstream issue #174](https://github.com/ZsoltMolnarrr/SpellEngine/issues/174), which caused a server crash when a melee skill broadcast effects without Better Combat installed.
- Clarified the roles of Spell Engine, Skill Tree (RPG Series), Pufferfish's Skills and Player Animator in the combined playtest guide.
- The isolated client joined a copied test world. The integrated server processed a Swipe attack-effects packet and stayed running. The Gradle build, unit tests and all three dedicated GameTests passed.
### [2026-11-08] Match skill connectors to tab themes

- Replaced the global gray connector with a solid color per tab. The four class tabs use their existing title accents and Weapon Skills uses cool steel blue. Connector geometry and purchase rules stay the same.
- Documented merge and push expectations in AGENTS.md.

### [2026-11-08] Integrate Everspring skill-tree playtest

- Folded the four Everspring class trees, Weapon Skills visual overlay, landscape assets, and client-only connector renderer into the single Echoes of Everspring JAR. The local standalone test project is no longer needed in the combined runtime.
- Added pinned, separately resolved RPG Series dependencies. See the [dependency lock](mods.lock.json) and [renderer decision](docs/decisions/0002-rpg-series-skill-playtest.md).
- Gradle build and two tooltip unit tests passed. All three dedicated GameTests passed, covering the NPC/quest integration and skill-tree purchase rules. See [features and playtest instructions](docs/development/COMBINED_PLAYTEST.md).


### [2026-11-08] Integrate NPC dialogue and item tooltips

- Added a single Echoes of Everspring Gradle build for Minecraft 1.21.1, NeoForge 21.1.265 and Java 21. The JAR combines the local RPGtestingNPC dialogue and FTB Quest prototype with the standalone Tooltip RPG renderer. It keeps the legacy NPC bindings, quest IDs, voice locations and item tooltip metadata.
- The client owns dialogue rendering, voices and animated item cards. The server validates dialogue choices and supply turn-ins. The prototype cast and chapters are development content. Original rose and thorn ornaments accompany Minecraft's container textures.
- The build, both tooltip unit tests and both dedicated-server NPC GameTests passed. The development client reached resource and audio initialization with Tooltip Overhaul 2.1.0. See [compatibility checks](docs/COMPATIBILITY_MATRIX.md) and the [integration guide](docs/development/PROTOTYPES.md).
- The next gameplay slice is the server-owned campaign quest flow. Live multiplayer and manual interaction with the combined client UI are pending.

### [2026-11-06] Focus Repository on Mod Development

- Removed empty scaffolding for a future modpack, installer, server deployment, separate campaign-world exports, and supporting tools. Preserved authored game and skill-tree design, original-art and mod source scaffolding, and compatibility research.
- Updated repository guidance and team workstreams to make the single NeoForge mod the current scope; future pack and world work is deferred. Client/server separation remains a mod requirement.
- No dependencies or gameplay changes. The repository still has no MDK or runnable build. Next: agree on platform and mod identity, then initialize the mod and implement a small tested vertical slice.


### [2026-11-06] Development Directory Scaffold and Team Boundaries

- Added one-mod source package reservations for all 22 concerns from AGENTS.md, runtime asset/data folders, pure-test and generated-resource reservations. No Java mechanics, loader metadata or Gradle tasks were fabricated.
- Added separate original-art, hand-authored Act I/II schematic, map manifest/export, launcher profile, dedicated-server operations, installer and tooling areas. Git-retained empty folders use `.gitkeep`; concern READMEs define responsibilities.
- Added `CONTRIBUTING.md`, a proposed workstream/contract handoff map, ADR template, testing/evidence guide, compatibility report index and PR template. No contributor assignments or architecture proposals were marked accepted.
- Added root ignore rules for secrets, game instances, builds, raw world saves, dependency JARs and release archives. Existing design and Obsidian content was preserved.
- `dev.echoesofeverspring` and `echoesofeverspring` are provisional filesystem names only. Exact platform versions, registry identity, package ownership, world topology and combat engine remain unresolved.
- Validation: directory/link checks and `git diff --check`; no build or in-game tests apply because no MDK or implementation exists. No dependencies added; no multiplayer state or world data changed.
- Next slice: approve platform/identity ADR, import matching NeoForge MDK, implement minimal Warrior server state/stat/unlock behavior with pure tests, then prove client and dedicated-server startup.


### [2026-11-06] Dedicated Server Architectural Scope
- **Commit:** `d4af592`
- **Scope & Details:**
  - Formally codified that an eventual dedicated server deployment is planned alongside the custom single-JAR mod, handcrafted campaign world, and modpack.
  - Updated [`AGENTS.md`](AGENTS.md), [`CLAUDE.md`](CLAUDE.md), [`README.md`](README.md), and [`docs/GAME_DESIGN.md`](docs/GAME_DESIGN.md) to require headless dedicated server compatibility at all times.
  - Enforced rules against client-class references in common/server logic, singleplayer-only assumptions, and shared player-state leaks.

### [2026-11-06] Minecraft Modding Developer Skill Integration
- **Commit:** `9459ba5`
- **Scope & Details:**
  - Integrated the full-stack `minecraft-modding` agent skill into [`.agents/skills/minecraft-modding/SKILL.md`](.agents/skills/minecraft-modding/SKILL.md).
  - Configured workflows for NeoForge 1.21.1 / Java 21, including Gradle/ModDevGradle commands, `DeferredRegister` patterns, event bus lifecycles, JSON datagen wiring, and standard asset checklists.

### [2026-11-06] Obsidian Interactive Skill Tree Suite Import
- **Commit:** `3df5744`
- **Scope & Details:**
  - Added the complete interactive Obsidian skill tree vault (`Obsidian Skill Tree Nodes/`) authored by Spencer.
  - Includes 4 class build planners (`Warrior`, `Mage`, `Archer`, `Priest`), 4 purchase ledger `.base` tables, 5 visual `.canvas` maps, and 128 individual markdown node notes across all 4 classes and 8 subclasses.

### [2026-11-06] Canonical Skill Tree Design Specification
- **Commit:** `bdc4b51`
- **Scope & Details:**
  - Established canonical [`docs/SKILL_TREES.md`](docs/SKILL_TREES.md) (balancing draft 2.1), settling core character progression and combat rules.
  - Locked 128 total nodes (32/class), 49 SP budget across levels 2–50, 64 SP cost for shared tree + 1 subclass branch (enforcing permanent scarcity), and progression level gates (25, 27, 30, 35, 40, 45 Ascension).
  - Codified combat stacking caps: +25% attack speed, 35% damage resistance, 30% max CDR, single-bucket +50% armor set multiplier, and no recursive proc loops.

### [2026-11-05] Initial Game Design Manuscript & Agent Guidelines
- **Commits:** `c190b55`, `1dc7f57`
- **Scope & Details:**
  - Uploaded author storyline manuscript [`docs/GAME_DESIGN.md`](docs/GAME_DESIGN.md) covering Act I (*The Illusion of Ever Spring*), Act II (*The Waking Nightmare*), world mechanics, bosses (*Frost Yeti*, *Black Dragon*, *Undead Yeti*), Ether Tears, and Pocket Hub.
  - Added [`CLAUDE.md`](CLAUDE.md) agent instructions aligned with binding [`AGENTS.md`](AGENTS.md).
  - Preserved third-party mod research and compatibility matrix ([`docs/MOD_COMPATIBILITY_RESEARCH.md`](docs/MOD_COMPATIBILITY_RESEARCH.md)).

