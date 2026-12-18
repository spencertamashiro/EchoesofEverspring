# Prototype compatibility checks

| Check | Observed result |
| --- | --- |
| Gradle `test build` | Build succeeded. Two tooltip metadata tests passed. |
| NeoForge `runGameTestServer` with Easy NPC Core and FTB Quests | Two required GameTests passed. Tests exercised repeated demo placement, custom NPC spawn and binding, dialogue payload serialization and FTB quest progression. Tooltip Overhaul was absent from the server mod list. |
| NeoForge `runClient` with Tooltip Overhaul 2.1.0 | Echoes of Everspring and Tooltip Overhaul loaded. Resource and audio initialization completed. FTB Library reported missing icon settings for some Easy NPC entities. |
| Combined skill, NPC and tooltip build | Two tooltip unit tests passed. All three GameTests passed, including skill prices, tier prerequisites, subclass and Ascension exclusions, and the Weapon Skills overlay. |
| Combined client quick-play | Both skill packs loaded and the player joined the isolated save. The client window stayed open after adding the texture iteration compatibility fix. |
| Spell Engine 1.9.8 melee regression | The isolated combined client joined a copied world. The integrated server stayed running after receiving a Swipe attack-effects packet without Better Combat. |
| 2026-11-14 support-mod merge: Gradle `build` | Build succeeded. 98 unit tests passed in 14 classes, run by the FML test launcher with Lodestone 1.8.2, Easy NPC, FTB Quests and the staged skill stack loaded. |
| 2026-11-14 support-mod merge: `runGameTestServer` | Nine runs across the three merge steps. Eight passed all 3 GameTests. One run on the fully merged tree failed `loadsandspends`: Pufferfish's Skills logged `Expected a valid reward type` for `puffish_skills:attribute` and skipped the Everspring pack. Six further runs of the same tree passed. Cause unknown; not checked against `main`. |
| 2026-11-14 support-mod merge: `runServer` (dedicated dev server, fresh world) | Reached `Done`. Both skill packs loaded. The log reported `The Void (voidworld:the_void) is loaded`. No error from Echoes of Everspring. Force-stopped after startup; no player joined. |
| 2026-11-14 support-mod merge: `runClient` to the title screen | Echoes of Everspring, Lodestone 1.8.2, FancyMenu 3.9.14, Melody, Konkrete, Tooltip Overhaul and the skill stack loaded together. `Loaded 306 of 306 effect files`. FancyMenu registered the `title_screen` layer. No warning named our namespaces. Force-stopped; the screen itself was not looked at. |
| 2026-11-14 support-mod merge: `runClient` joining a copied save | Not completed. The client stopped at Minecraft's backup confirmation screen, which needs a click. In-world rendering, `/fx`, `/voidworld` and the themed HUD and containers are unverified in the merged build. |
| 2026-11-16 dependency lock: Gradle `build` | Build succeeded. 106 unit tests passed in 15 classes, the 98 from before plus the 8 of `ModLockTest`. `verifyModLock` reported `21 mods verified by SHA-512`. |
| 2026-11-16 dependency lock: `gradlew dependencies` before and after | `compileClasspath`, `runtimeClasspath` and `clientMods` reports were identical before and after the build read `mods.lock.json`. The `skillMods` report prints `No dependencies` both times because staged file dependencies are not listed, so it shows nothing; the hash check and the GameTest run below cover that stack. |
| 2026-11-16 dependency lock: published hashes | The SHA-512 of all 17 Modrinth-hosted files equals the value returned by the Modrinth API. The four Maven-hosted files (FTB Quests, FTB Library, FTB Teams, Architectury) were hashed from the resolved files; no published hash was compared. |
| 2026-11-16 dependency lock: deliberate rule violations | With seven rules broken on purpose, `ModLockTest` failed seven of its eight tests, each naming the violation. `verifyModLock` failed on an altered hash and, with one lock entry removed, on the then-unpinned JAR. `lockEntriesAreComplete` and three branches of other tests were not exercised. Files were restored and the build above was run afterwards. |
| 2026-11-16 dependency lock: `runGameTestServer` | Two runs, the second on the final build script. Both passed all 3 required GameTests. Both skill packs loaded. The Void logged as not loaded, which is expected on the GameTest server. |
| 2026-11-16 dependency lock: `runServer` and `runClient` | Not run. No Java, resource, mod metadata or resolved dependency changed since the 2026-11-14 rows. |
| Manual client interaction and live multiplayer | Pending. |

These checks ran in isolated development instances. The [integration guide](development/PROTOTYPES.md) records the dependency versions and launch commands.
