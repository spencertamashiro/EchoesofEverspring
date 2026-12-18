# Merged support mods

Echoes of Everspring now contains three more systems that began as standalone sandboxes: the Void dimension, the MinecraftFx effect library and the Spring/Abyss GUI skin. [Decision 0003](../decisions/0003-support-mod-consolidation.md) records why and how. The NPC, tooltip and skill-tree prototypes were merged earlier; see [the prototype guide](PROTOTYPES.md) and [the combined playtest](COMBINED_PLAYTEST.md).

Each system keeps the content namespace of its old mod ID. The Java lives under `dev.echoesofeverspring` and the mod ID is `echoesofeverspring`.

| System | Common code | Client code | Content namespace |
| --- | --- | --- | --- |
| The Void | `world.voidworld`, `registry.VoidRegistry`, `commands.VoidCommand` | `client.voidworld` | `voidworld` |
| MinecraftFx | `fx` | `client.fx` | `minecraftfx` |
| GUI skin | `gui`, `gui.api` | `client.gui`, `client.mixin.GuiGraphicsSkinMixin` | `everspring_gui` |

## The Void

A flat dimension, `voidworld:the_void`, built as a stage for boss fights. One layer of the invisible, unbreakable `voidworld:void_floor` lies at y = 64, so players stand at y = 65. The sky, black hole, water surface, fog and lightmap are client-only and drawn behind the world. Read [the rendering contract](VOID_RENDERING.md) before building a fight there.

- `/voidworld enter [players]` sends players to the Void and remembers where they were.
- `/voidworld leave [players]` sends them back, or to world spawn if that place is gone.
- Both need permission level 2. They are operator tools, not player travel.
- The return point is the player attachment `voidworld:return_point`.
- On server start the log says whether the dimension loaded. The GameTest server builds its own world without datapack dimensions, so it always logs `The Void (voidworld:the_void) is not loaded`. That line is expected there and nowhere else.
- An existing world shows Minecraft's backup confirmation once after the dimension is added.

## MinecraftFx

306 data-driven particle effects with matching sounds, drawn by Lodestone. Effects are client resources at `assets/minecraftfx/fx/<category>/<name>.json`; the server only sends one small packet per nearby player.

```mcfunction
/fx play minecraftfx:impact/critical_spark
/fx play minecraftfx:ice/frost_nova ~ ~ ~ 0.5 tint=#33AAFF
/fx visual minecraftfx:fire/meteor_strike ~ ~ ~5
/fx sound minecraftfx:fire/meteor_strike
```

Syntax: `/fx play|visual|sound <effect> [<pos> [<scale> [<options>]]]`, permission level 2. Options are `tint=`, `facing=`, `up=`, `volume=`, `pitch=` and `force=`.

From server code:

```java
MinecraftFx.play(serverLevel, ResourceLocation.parse("minecraftfx:impact/critical_spark"), hitPos, towardsAttacker);
MinecraftFx.play(serverLevel, effectId, pos, FxOptions.facing(normal).withScale(2).withTint(0x33AAFF));
```

Effects are cosmetic. Nothing is simulated on the server, so no damage, cooldown or unlock may depend on one. The effect format, sound catalog and authoring tools are documented in the public [MinecraftFx repository](https://github.com/spencertamashiro/MinecraftFx). Adding an effect means adding its JSON and sound here and raising the counts asserted in `EffectDefinitionTest`.

## GUI skin

Two themes, Spring and Abyss, re-skin vanilla container screens, the recipe book and the hotbar, selection frame, offhand slot and experience bar. Only the image changes; positions, sizes, slots and hit boxes stay vanilla.

**How a draw call gets themed.** `GuiGraphicsSkinMixin` passes each texture or sprite ID to `GuiSkin`. `SkinSurface` decides whether the ID may be themed: only the `minecraft` namespace, and only registered path prefixes. `SkinPaths` maps it into the active theme's folder. A file the theme lacks falls back to vanilla.

```
texture  minecraft:textures/gui/container/furnace.png
      -> everspring_gui:textures/gui/themes/<theme>/container/furnace.png
sprite   minecraft:hud/hotbar
      -> everspring_gui:themes/<theme>/hud/hotbar
decor    everspring_gui:textures/gui/themes/<theme>/decor/<name>.png
```

`<theme>` is `spring` or `abyss`. These IDs name asset folders; do not rename them. To re-skin more art, put the PNG at the mirrored path in both theme folders and run the tests. `ThemeAssetsTest` fails when the themes do not mirror each other file for file and size for size.

**Who switches the theme.** Only code does, through `EverspringGuiApi.setTheme(GuiTheme)` on the client. There is no config entry, keybind or command. The theme is display state: it resets to Spring on every logout, and it is not saved. The story service should own the Act flag on the server, sync it, and call `setTheme` in its client handler after each login. **Nothing calls it yet**, so every session shows Spring.

**Title screen.** The Everspring title screen is a FancyMenu 3.9.14 layout, not Java. FancyMenu reads layouts only from `<game dir>/config/fancymenu/`. The JAR ships the art and lang keys; [`fancymenu/`](../../fancymenu/) holds the layout. `gradlew runClient` runs `installFancyMenuLayout`, which copies it into `run/client/config/fancymenu/` without overwriting an existing layout. Pass `-PrefreshLayout` to replace it. Without the layout the title screen stays vanilla.

The layout addresses the language and accessibility buttons by FancyMenu's numeric IDs `376388` and `604388`, because the named IDs do not match on NeoForge 21.1. Re-check them after any FancyMenu or NeoForge bump; `FancyMenuLayoutTest` documents the arithmetic.

## Dependencies added by the merge

The merge added the `fx` group (Lodestone 1.8.2, both sides) and the `title-screen` group (FancyMenu 3.9.14 with Melody 1.0.10 and Konkrete 1.9.9, client only). [`mods.lock.json`](../../mods.lock.json) pins each file with its official download, SHA-512 and license, and `gradlew verifyModLock` checks the resolved files against those hashes. On 2026-11-16 all four hashes also matched the values published by the Modrinth API.

- **Lodestone license.** Modrinth and the GitHub repository state LGPL-3.0. The `neoforge.mods.toml` inside the 1.8.2 JAR says `GPLv3`. Resolve that with the authors before distributing anything. Lodestone's own Maven carries only numbered CI builds, so the build pins the published file through Modrinth's Maven.
- **FancyMenu license.** DSMSLv3.1 lets a pack reference the mod from its official pages. Its JAR must never be embedded, re-uploaded or mirrored. FancyMenu requires Melody and Konkrete.
- No JAR is committed or shaded. Our Java imports Lodestone's particle API and nothing from FancyMenu, Melody or Konkrete.

## What was left in the standalone projects

- `tooltipRPGtesting/experimental-items`: sample items, combat sandbox, abyss dimension and worm boss.
- The Void's screenshot harness and the GUI project's `devtools` mod with its `/everspring_gui_dev theme` command.
- Art and sound generators. The Void's palette in `VoidPalette.java` and the black-hole constants in `BlackHole.java` must still match the generator script in that project; `TexturesTest` checks the shipped textures against them.
- The GUI project's `fancyMenuPackConfig` zip task, which belongs to the deferred modpack work.
