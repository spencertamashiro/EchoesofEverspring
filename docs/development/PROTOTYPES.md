# NPC and tooltip prototypes

Echoes of Everspring 0.1.0 combines the NPC dialogue and quest prototype from `RPGtestingNPC` with the standalone `tooltips-only` module from `tooltipRPGtesting`. The bundled NPCs and quests are sample content for development worlds.

## Build and try it

Use Java 21 with Minecraft 1.21.1 and NeoForge 21.1.265. From the repository root, run `./gradlew test build`, `./gradlew runClient`, or `./gradlew runGameTestServer`. On Windows, use `.\gradlew.bat` in place of `./gradlew`. Development runs use separate directories below `run/`.

- Run `/rpgtestingnpc demo` on clear ground with operator permission, then right-click a resident. See the [NPC authoring guide](NPC_AUTHORING.md) for custom residents, quest assignment, and voice packs.
- Try the example `/give` command in the [tooltip attribute guide](TOOLTIP_ATTRIBUTES.md). Tagged items show a painted card and expose readable tooltip text to narration. The client also renders the authored rose and thorn corner ornaments. Container panels use Minecraft's own textures.

## Dependencies

The Gradle runs resolve every dependency from its publisher. [`mods.lock.json`](../../mods.lock.json) pins each one with its version, official download, SHA-512, license and the mods it requires; `gradlew modLockReport` prints what was resolved. For an external game instance, install the same files alongside the Echoes of Everspring JAR.

This prototype uses the `npc-quests` group (Easy NPC Core, FTB Quests, FTB Library, FTB Teams, Architectury API) on both sides and the `tooltips` group (Tooltip Overhaul) on the client. Easy NPC's MIT license and Tooltip Overhaul's GPL-3.0 cover code only; their assets have separate terms. The FTB mods are All Rights Reserved. To change a dependency, follow the [mod integration standard](MOD_INTEGRATION.md).

[ModDevGradle 2.0.148](https://github.com/neoforged/ModDevGradle) and the Gradle 9.2.1 wrapper provide the build. [JUnit Jupiter 5.11.4](https://github.com/junit-team/junit5/tree/r5.11.4) and Gson 2.10.1 are test dependencies. The JAR includes the MIT notices for imported Tooltip RPG code and [PixelFX animation atlases](https://github.com/patch-gg/pixelfx/tree/a84159688af3ca37a4be05a0d422b94451b2e24e). External dependency JARs resolve separately.

## Prototype data

Replace the standalone RPGtestingNPC and Tooltip RPG - Tooltips JARs with Echoes of Everspring on both ends of a multiplayer connection. Keep Tooltip Overhaul on the client. It retains the prototype's NPC tags, server config paths, FTB chapter and task IDs, voice resource locations, and tooltip item data key. It uses Echoes of Everspring packet IDs, so use matching JAR versions on both ends. The NPC system can spawn residents in response to operator commands and initializes the bundled FTB chapter files in the instance config.
