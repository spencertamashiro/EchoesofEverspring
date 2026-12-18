# 0004. One lock file and one procedure for mod integration

**Status** Proposed. Implemented on `feature/merge-support-mods` at Spencer's request on 2026-11-16; not yet reviewed or accepted.

## Context

Decisions [0001](0001-prototype-platform.md), [0002](0002-rpg-series-skill-playtest.md) and [0003](0003-support-mod-consolidation.md) folded six sandbox mods into this JAR and brought in 21 third-party mods. Each merge recorded its dependencies in a different place:

- Seven mods were pinned inline in `build.gradle`.
- Eleven were pinned in `docs/development/skill-dependencies.lock.json`, a build input stored among the docs.
- Three arrived through FTB Quests' Maven POM and were pinned nowhere.
- Hashes existed for fifteen of the 21. No task checked any of them, and a JAR staged under `run/skill-dependencies` replaced the download unverified.
- Versions and licenses were repeated in three guides and in `neoforge.mods.toml`.
- Nothing recorded which mod needs which, or which of our packages may import a mod. AGENTS.md §4 asks for `compat/<modname>/` adapters; none exists.
- Several guides still said that no build, test suite or accepted platform existed.

## Decision

1. **One lock.** [`mods.lock.json`](../../mods.lock.json) at the repository root declares every third-party mod, the dependency groups, the six merged modules, every resource namespace and the allowed crossings from common to client code. It also pins the Minecraft, NeoForge and Java versions; `build.gradle` reads the NeoForge version and the Java toolchain from it.
2. **The build reads the lock.** [`gradle/mod-lock.gradle`](../../gradle/mod-lock.gradle) adds each mod to its Gradle configurations. No build file names a mod coordinate. The same Maven hosts are used. The staged-file fallback under `run/skill-dependencies`, which applied to the eleven skill-stack mods, now applies to every Modrinth entry; no other mod has a staged file today, so what resolves is unchanged.
3. **Hashes are enforced.** `verifyModLock` is part of `check`. It fails on a resolved NeoForge mod JAR that is missing from the lock, whichever host or POM brought it, and on one that does not match its SHA-512.
4. **Values come from the artifact.** `modLockReport` prints each JAR's mod ID, license and required dependencies from its own `neoforge.mods.toml`. Lock entries are filled from that output and the host's API, not from memory.
5. **Drift fails the build.** [`ModLockTest`](../../src/test/java/dev/echoesofeverspring/architecture/ModLockTest.java) compares the lock with `neoforge.mods.toml`, the build files, every import line and the resource tree.
6. **One procedure.** [The mod integration standard](../development/MOD_INTEGRATION.md) has a checklist for adding a third-party mod and one for merging a sandbox mod. It is derived from what 0001 to 0003 did.
7. **New integrations use adapters.** A new third-party import goes in `dev.echoesofeverspring.compat.<modid>`. Existing imports stay where they are and are listed below.

## Known deviations in the current tree

The lock records these as they are, so the checks pass today and catch any spread.

| Deviation | Where | Fix, when someone takes it |
| --- | --- | --- |
| FTB Quests and FTB Library are imported in `npc/`, not `compat/ftbquests/`. | `QuestBridge`, `NpcSupplyTask`, `QuestChapters`, `SmokeGameTests` | Give `npc` a small quest-progress interface and move the FTB code behind it. This needs `Cast.Resident` and `Cast.Line` made public and the GameTest moved, so it is a design change, not a file move. |
| Lodestone is imported in `fx/` and `client/fx/`. | `MinecraftFx` registers `LodestoneWorldParticleType`; `client.fx` draws with it | The fx module is the Lodestone-facing layer. Accept as is, or split the particle registration out. |
| Pufferfish's Skills is imported in `client/mixin/` and `skills/`. | `ConnectionRendererMixin`, `SkillTreeSmoke` | None needed while the mixin exists. It forces the exact pin `[0.16.8]`. |
| Two common classes import client classes. | `fx.MinecraftFx`, `gui.api.EverspringGuiApi` | Both guard the call with a lambda or a dist check. The dedicated dev server booted with them on 2026-11-14. AGENTS.md §1 asks for zero such references. |
| One mixin config, named for one module, holds every client mixin. | `everspring_skills.mixins.json` | Rename to `echoesofeverspring.mixins.json`. A rename is proven only by a client launch. |
| `skillMods` and `run/skill-dependencies` are names from the skill merge but now serve every staged mod. | `gradle/mod-lock.gradle` | Rename with the run-directory tasks. |
| `registry/` and `commands/` hold only Void classes; `/fx` and `/rpgtestingnpc` register inside their own modules. | `VoidRegistry`, `VoidCommand` | Pick one pattern in a later decision. |

## Open questions for the owners

This decision changes none of these.

1. **Magic.** Spell Engine and Spell Power load as requirements of Skill Tree (RPG Series). AGENTS.md §4 defers third-party magic systems until a design decision.
2. **Combat.** Player Animator and Cloth Config load without Better Combat. The combat owner is undecided.
3. **Curios.** No locked mod requires it, in JAR metadata or on Modrinth. Removing it needs a client and server boot of the skill group.
4. **FancyMenu.** Required on clients although no Java imports it. Optional is possible.
5. **Licenses.** Lodestone is LGPL-3.0 on Modrinth and `GPLv3` in its JAR. Spell Power is LGPL-3.0-only on Modrinth and `GPL-3.0` in its JAR. Both are marked `UNRESOLVED` in the lock.
6. **Easy NPC.** Only the Core module is installed. AGENTS.md §4 asks for matching Core and Config UI modules if it is adopted.
7. **Quest rewards.** The sample chapters grant item rewards through the FTB quest book. AGENTS.md §4 routes rewards through our own idempotent server transactions. The chapters are prototype content.
8. **Decisions 0001 to 0003** are implemented but none is accepted.

## Consequences

- Adding, bumping or removing a mod is an edit to the lock plus the matching `neoforge.mods.toml` block.
- `docs/development/skill-dependencies.lock.json` is removed. Its eleven entries are in the lock with the same files, URLs and hashes.
- `gradlew build` now resolves the client-only and staged mods in order to hash them. Unit tests rerun when the lock or a Gradle script changes.
- No Java in `src/main` changed. No mod ID, namespace, packet, attachment, version range or run task changed, so saved worlds and multiplayer compatibility are unaffected.

## Validation

See the rows dated 2026-11-16 in the [compatibility matrix](../COMPATIBILITY_MATRIX.md). Acceptance is pending review.
