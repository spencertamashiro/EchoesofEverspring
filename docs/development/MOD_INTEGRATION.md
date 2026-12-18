# Mod integration standard

How to add, bump or remove a third-party mod, and how to merge one of our sandbox mods into the Echoes of Everspring JAR. It applies to people and AI agents alike. [AGENTS.md](../../AGENTS.md) §4 sets the rules; this page is the procedure that satisfies them. [Decision 0004](../decisions/0004-mod-integration-standard.md) records why, and lists where the current tree still deviates.

## The three parts

| Part | Role |
| --- | --- |
| [`mods.lock.json`](../../mods.lock.json) | The only place a third-party mod or a merged system is declared. |
| [`gradle/mod-lock.gradle`](../../gradle/mod-lock.gradle) | Resolves every mod from the lock. Provides `verifyModLock` and `modLockReport`. |
| [`ModLockTest`](../../src/test/java/dev/echoesofeverspring/architecture/ModLockTest.java) | Fails the build when code, `neoforge.mods.toml`, build files or resources drift from the lock. |

`gradlew build` runs both checks. A failure means two places disagree. Fix the disagreement; do not loosen the check.

```
gradlew modLockReport    # file, SHA-512, mod ID, license and declared dependencies of every resolved mod JAR
gradlew verifyModLock    # every resolved mod JAR against its pinned SHA-512
gradlew build            # compile, unit tests including ModLockTest, verifyModLock
```

## Current map

A snapshot from 2026-11-16. The lock is authoritative.

```
echoesofeverspring (one JAR)
  npc        easy_npc
             ftbquests -> ftblibrary, ftbteams, architectury
  tooltips   tooltipoverhaul                              client only
  skills     puffish_skills                               exact pin: a client mixin patches it
             skill_tree_rpgs                              exact pin: our data overlays its Weapon Skills tab
               -> spell_engine -> cloth_config, playeranimator, forgified fabric api, accessories -> owo
               -> spell_power  -> fabric_api_base (inside Forgified Fabric API)
               -> ranged_weapon_api
             curios                                       nothing requires it; kept pending a boot test
  fx         lodestone
  gui        fancymenu -> konkrete, melody                client only
  void       no third-party mod
```

Six systems began as standalone mods and now live in the one JAR as **modules**. Each keeps its old mod ID as a content namespace, and `neoforge.mods.toml` declares that old mod incompatible.

| Module | Came from | Old mod ID, kept as namespace | Java packages |
| --- | --- | --- | --- |
| `npc` | RPGtestingNPC | `rpgtestingnpc` | `npc`, `client.npc` |
| `tooltips` | tooltipRPGtesting, tooltips-only module | `tooltiprpg_tooltips` (assets use `echoesofeverspring`) | `tooltip`, `client.tooltip` |
| `skills` | EverspringSkillTree | `everspring_skills` | `skills`, two mixins in `client.mixin` |
| `void` | MinecraftVoidWorld | `voidworld` | `world.voidworld`, `client.voidworld` |
| `fx` | minecraftFx | `minecraftfx` | `fx`, `client.fx` |
| `gui` | EchoesOfEverSpringGUI | `everspring_gui` | `gui`, `client.gui`, one mixin in `client.mixin` |

## Lock entry for a third-party mod

| Field | Meaning | Where the value comes from |
| --- | --- | --- |
| `id` | Lock key. The Modrinth slug or the Maven artifact name. | Host page |
| `modId`, `version` | Runtime mod ID and release. | `gradlew modLockReport`, which reads the JAR |
| `group` | Dependency group. Groups are toggled and tested as one unit. | `groups` in the lock |
| `side` | `client` or `both`. | Host page and how we install it |
| `source` | `modrinth` with `project`, `projectId`, `versionId`; or `maven` with `repository`, `coordinate`. | Host page |
| `file`, `url`, `sha512` | The published file, its official download and its hash. | Host API; `modLockReport` must print the same hash |
| `license`, `jarLicense`, `licenseNote` | License on the host page; the string inside the JAR when it differs; terms for assets and packs. Start the note with `UNRESOLVED:` when the two disagree or a term is unknown. | Host page and `modLockReport` |
| `gradle` | Gradle configurations that receive the mod. See the table below. | Our choice |
| `declared` | Our `[[dependencies.echoesofeverspring]]` entry: `type`, `versionRange`, `ordering`, `side`. Only for mods our JAR itself needs. | Our choice |
| `requires`, `provides` | Mod IDs this JAR needs, and extra mod IDs it supplies. | `modLockReport` plus the host page's required list |
| `javaPackages`, `allowedIn` | Import prefixes of the mod, and the only packages of ours that may import them. | Our choice |
| `mixins` | Our mixin classes that patch this mod. | Our code |
| `keep` | Why a mod stays although nothing requires it. | Our choice |

| `gradle` value | Use when |
| --- | --- |
| `implementation` | Our Java imports the mod and it runs on both sides. |
| `compileOnly` with `skillMods` | Our Java imports it, and it must load as a staged mod JAR. |
| `skillMods` | Runtime only, both sides. Copied into every run directory and the unit-test game directory. The name is historical. |
| `clientMods` | Runtime only, client. Copied into `run/client/mods`. |
| empty | It arrives through another locked mod's Maven POM. It is still locked and hash-checked. |

A module entry holds `id`, `origin`, `standaloneModId`, `packages`, `commonEntry`, `clientEntry`, `groups`, `decision`, `keptIds`, `protocol` and `leftBehind`. Top-level `namespaces`, `sharedPackages` and `clientBridges` name the owner of every resource namespace, the packages several modules share, and the common classes allowed to reach client code.

## Procedure A: add or bump a third-party mod

1. **Ownership.** Read AGENTS.md §4, "Required ownership choices". A mod that touches combat, travel, quests, NPCs, the map, loot or magic needs a decision record before any code. Write it from [the template](../decisions/TEMPLATE.md).
2. **Eligibility.** On the official host, find the exact Minecraft 1.21.1 NeoForge file. Note the project, version ID, download URL, code license, asset license and whether a pack may include it. A public listing is not permission to redistribute. Leave an unknown as unknown.
3. **Branch.** Work on `feature/add-<modid>`. One dependency group per branch.
4. **Lock entry.** Add the entry with `id`, `name`, `group`, `side`, `source`, `file`, `url` and `gradle`. A new Maven host also needs a `repositories` entry in `build.gradle` with an `includeGroup` filter. Never use a mirror, `mavenLocal`, a dynamic version or a committed JAR.
5. **Read the artifact.** Run `gradlew modLockReport`. Copy `modId`, `version`, `sha512` and the license string from its output. Add every `required` line to `requires`, and add the host page's required dependencies too.
6. **Check the hash.** Compare `sha512` with the host's own value. For Modrinth that is `https://api.modrinth.com/v2/version/<versionId>`. Stop if they differ.
7. **Close the graph.** Every mod ID in `requires` must be the `modId` or a `provides` of a locked mod. Repeat steps 4 to 6 for each missing one.
8. **Declare it**, only if our JAR needs it at runtime. Add `declared` to the entry and the same block to `neoforge.mods.toml`. Use one exact version such as `[1.4.4]` when a mixin or a data overlay depends on the mod's internals.
9. **Write the adapter.** New integrations import the mod only in `dev.echoesofeverspring.compat.<modid>` (or `dev.echoesofeverspring.client.compat.<modid>` for client code). List those packages in `allowedIn`. Stats, combat, story and skills code calls an interface that our feature owns. For an optional mod, keep every reference in a class that loads only after `ModList.get().isLoaded(...)` returns true; a mod-presence check in the same class as the import does not stop the JVM from loading it.
10. **Authority.** A third-party UI or callback never grants Gold, XP, flags or items. It asks our server service, which validates and applies the change once.
11. **Verify, one group at a time.** Run `gradlew build`, `gradlew runGameTestServer`, `gradlew runServer` and `gradlew runClient`. A declared-optional mod also needs a run without it.
12. **Record.** Add `docs/compat-tests/<modid>-<version>.md` from the [POC template](../MOD_COMPATIBILITY_RESEARCH.md#poc-test-template), dated rows in the [compatibility matrix](../COMPATIBILITY_MATRIX.md) for what you ran, and an [UPDATES.md](../../UPDATES.md) entry. Report not-run checks as not run.

**Bumping** a mod changes `source`, `version`, `file`, `url` and `sha512` together, then repeats steps 5 to 12. The install tasks copy and never delete, so move the old JAR out of `run/*/mods` and `run/skill-dependencies` by hand.

**Removing** a mod deletes its lock entry, its `declared` block in `neoforge.mods.toml`, its adapter package and its `requires` mentions. Then repeat steps 11 and 12. Removal changes what a saved world can load, so test with a copied save.

## Procedure B: merge a sandbox mod into the JAR

Use this for our own standalone mods. Third-party code is never merged, shaded or copied.

1. **Decide first.** Write a decision record that lists what moves, what stays behind and which IDs are kept. Diff the sandbox against this repository; an earlier merge may already hold newer code.
2. **Copy, never move.** Treat the sandbox project as read-only.
3. **One mod, one Java root.** Common code goes to `dev.echoesofeverspring.<module>` and client code to `dev.echoesofeverspring.client.<module>`. There is no second mod ID.
   - Common entry: a static `register(IEventBus)` called from `EchoesOfEverspring`.
   - Client entry: a class annotated `@Mod(value = EchoesOfEverspring.ID, dist = Dist.CLIENT)`.
4. **Keep content IDs.** Blocks, dimensions, attachments, effect and sound IDs, lang keys, tags and config paths keep the sandbox's namespace, because saved worlds and authored content hold them. Record them in `keptIds`.
5. **Rename protocol IDs.** Packets and other client-server handshakes use the `echoesofeverspring` namespace. Record them in `protocol`. Both ends then need the same JAR.
6. **Resources.** Copy the namespaces under `assets/` and `data/`. Copy license and attribution notices into `META-INF/`. Mixins join the existing mixin config.
7. **Lock.** Add the module entry, a `namespaces` entry for each resource namespace, and a `clientBridges` entry for each common class that must reach client code. Bring third-party dependencies in through Procedure A.
8. **Reject the standalone mod.** Add an `incompatible` block for the old mod ID to `neoforge.mods.toml`.
9. **Tests.** Port the sandbox's unit tests. Pass paths they need as system properties in the `test` block of `build.gradle`.
10. **Leave tools behind.** Capture harnesses, dev-only mods and asset generators stay in the sandbox. List them in `leftBehind`.
11. **Verify and record** as in Procedure A, steps 11 and 12. The dedicated server run matters most here: it proves the common entry loads no client class.

## What the build enforces

| Check | Rule |
| --- | --- |
| `verifyModLock` | Every resolved JAR that carries a `neoforge.mods.toml` is in the lock, whichever host or POM brought it, and matches its SHA-512. A staged file under `run/skill-dependencies` is checked the same way. NeoForge's own artifacts are exempt; `platform.neoforge` pins them. |
| `lockEntriesAreComplete` | Required fields, unique IDs, known group and side, one exact pinned file. A client-only mod is importable only under `client`. |
| `everyRequirementIsPinned` | Each `requires` is provided by a locked mod. A mod nobody needs has a `keep` reason. |
| `modsTomlMatchesTheLock` | `neoforge.mods.toml` and the lock declare the same dependencies, ranges, sides and incompatible mods, and the platform versions match. |
| `buildFilesHoldNoModCoordinates` | No Gradle file pins a mod. |
| `thirdPartyImportsStayInsideTheirPackages` | A third-party import belongs to a locked mod and sits in one of its `allowedIn` packages. |
| `clientCodeStaysBehindItsBoundary` | No vanilla or NeoForge client class is imported outside `client`. Only a declared bridge imports our client code. |
| `everyPackageAndNamespaceHasAnOwner` | Every Java package and resource namespace belongs to a module, a shared package or `core`. Each common entry is called from `EchoesOfEverspring`. |
| `thirdPartyMixinsArePinnedExactly` | A mixin into a third-party mod is listed on that mod, and the mod is pinned to one exact version. |

The checks read import lines and metadata. They do not see a fully qualified class name used without an import, reflection, license terms, or anything that only shows at runtime. Steps 2, 10 and 11 remain a person's or agent's responsibility.
