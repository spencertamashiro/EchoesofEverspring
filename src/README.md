# Mod source layout

The root Gradle project builds one mod JAR with ID `echoesofeverspring`.

- `main/java/dev/echoesofeverspring/npc/` owns server-authoritative NPC dialogue and prototype quests.
- `main/java/dev/echoesofeverspring/tooltip/` owns item metadata used by the renderer.
- `main/java/dev/echoesofeverspring/client/` owns physical-client UI and sound, including the Void sky (`voidworld`), the effect renderer (`fx`) and the GUI skin (`gui`).
- `main/java/dev/echoesofeverspring/world/voidworld/`, `registry/` and `commands/` own the Void dimension, its registrations and `/voidworld`.
- `main/java/dev/echoesofeverspring/fx/` owns the MinecraftFx server API, packet and `/fx` command.
- `main/java/dev/echoesofeverspring/gui/` owns the Spring/Abyss theme API.
- `main/resources/` contains loader metadata, authored content and asset notices.
- `test/java/` contains unit tests for tooltips, the Void, the effect catalog, the GUI themes and the FancyMenu layout, and `architecture/ModLockTest`, which holds the sources to [`mods.lock.json`](../mods.lock.json). They run inside FML. `SmokeGameTests` and its template are available to the Gradle GameTest server.

Each merged system is a module with its own packages; the lock lists them and names the owner of every package and resource namespace. Follow [the mod integration standard](../docs/development/MOD_INTEGRATION.md) before adding a package that imports a third-party mod.

See [the prototype integration guide](../docs/development/PROTOTYPES.md) for startup commands and legacy IDs, and [the support-mod guide](../docs/development/SUPPORT_MODS.md) for the Void, MinecraftFx and GUI skin.
