# 0003. Fold the support mods into the Echoes of Everspring JAR

**Status** Proposed. Implemented on `feature/merge-support-mods` at Spencer's request on 2026-11-14; not yet reviewed or accepted.

## Context

Six local projects were built beside this repository as sandboxes: RPGtestingNPC, tooltipRPGtesting, EverspringSkillTree, MinecraftVoidWorld, MinecraftFx and EchoesOfEverSpringGUI. AGENTS.md §1 requires one built JAR for original gameplay. Decisions [0001](0001-prototype-platform.md) and [0002](0002-rpg-series-skill-playtest.md) already merged the NPC, tooltip and skill-tree work. A comparison on 2026-11-14 found those three sources equal to or older than the code here, so nothing was ported from them again.

## Decision

1. **One mod, one Java root.** Void World, MinecraftFx and the GUI skin move under `dev.echoesofeverspring`. Their common wiring is called from `EchoesOfEverspring`; each client entry point is another `@Mod(value = "echoesofeverspring", dist = CLIENT)` class, as `RpgClient` already was.
2. **Content namespaces stay as they were.** `voidworld`, `minecraftfx` and `everspring_gui` remain the namespaces of blocks, the dimension, tags, effect and sound IDs, textures and lang keys. This follows 0001 and 0002. Saved worlds hold `voidworld:void_floor`, `voidworld:the_void` and the `voidworld:return_point` attachment. All 306 effect files, `sounds.json` and the particle definitions name `minecraftfx:`. The FancyMenu layout and the theme folders name `everspring_gui:`.
3. **Protocol IDs use `echoesofeverspring`.** The effect packet is `echoesofeverspring:play_effect` (registrar version `4`, unchanged) and the `/fx` suggestion provider is `echoesofeverspring:fx_effects`.
4. **The standalone mods are declared incompatible.** `neoforge.mods.toml` rejects `voidworld`, `minecraftfx`, `everspring_gui`, `tooltiprpg_tooltips`, `rpgtestingnpc` and `everspring_skills`, since each would register the same content twice.
5. **The GUI skin replaces the rose-corner decoration.** `ContainerThemes` is removed. Its eight rose PNGs move to `art/textures/gui/rose-corners/` as source art; the skill atlases still contain scaled copies. The tooltip code was not ported from the GUI project because it is identical to the code already here.
6. **Nothing calls the theme API yet.** `EverspringGuiApi.setTheme` is the only way to switch Spring/Abyss, and it is reserved for the story service once an Act flag exists. Until then every session shows Spring. The removed `ContainerThemes` switched ornaments in a `tooltiprpg:abyss` dimension, which this mod never defined.
7. **Unit tests run inside FML.** The effect catalog test resolves particle sheets from the registry, so the mod must be loaded. `installSkillMods_junit` stages the skill stack into `build/minecraft-junit/mods` for that.

## Dependencies added

| Dependency | Pin | Side | License |
| --- | --- | --- | --- |
| [Lodestone](https://modrinth.com/mod/lodestonelib/version/CohX6yP1) | 1.8.2, Modrinth `lodestonelib` (`bN3xUWdo`), version `CohX6yP1` | Client and server, required | LGPL-3.0 on Modrinth and GitHub; `GPLv3` in the JAR's own `neoforge.mods.toml` |
| [FancyMenu](https://modrinth.com/mod/fancymenu/version/P9dDosz2) | 3.9.14, version `P9dDosz2` | Client, required | DSMSLv3.1 |
| [Melody](https://modrinth.com/mod/melody/version/efcdRVZP) | 1.0.10, version `efcdRVZP` | Client (FancyMenu needs it) | MIT |
| [Konkrete](https://modrinth.com/mod/konkrete/version/stJDU839) | 1.9.9, version `stJDU839` | Client (FancyMenu needs it) | Apache-2.0 |

All four resolve from Modrinth's Maven and none is shaded, committed or shipped. The Lodestone license mismatch is unresolved; settle it with the authors before distributing. FancyMenu's license allows a pack to reference the mod only. Hashes are in the [support-mod guide](../development/SUPPORT_MODS.md).

## Consequences

- The JAR grows by roughly 11 MB to about 18 MB. About 8 MB of that is the 306 effect sounds.
- Lodestone becomes a hard requirement on servers. FancyMenu, Melody and Konkrete become hard requirements on clients. Making FancyMenu optional is possible, because no Java imports it and the title screen falls back to vanilla; it is required here only because the GUI project declared it so.
- The Void is a flat, data-defined stage for boss fights. It is not campaign terrain and it does not settle the Act I/II dimension topology, which still needs its own decision. `/voidworld enter` is an operator command, not player travel; Ether Tear rules are untouched.
- Adding the Void dimension makes an existing world show Minecraft's backup confirmation once when it is next opened.
- The mixin `GuiGraphicsSkinMixin` targets vanilla `GuiGraphics` only. It joins the existing mixin config.

## Not merged

- `tooltipRPGtesting/experimental-items` (sample items, combat sandbox, abyss dimension and worm boss). It overlaps the combat, boss and dimension ownership rules in AGENTS.md and needs its own design decisions.
- The Void capture harness, the GUI `devtools` mod and its `/everspring_gui_dev theme` command.
- Art and sound generators (`tools/` in each project). Regenerate assets in the standalone projects and copy the results.
- The GUI project's `fancyMenuPackConfig` zip task. Modpack deliverables are deferred by AGENTS.md §3; `fancymenu/` holds the layout and `installFancyMenuLayout` installs it for the dev client.

## Validation

See the dated rows in the [compatibility matrix](../COMPATIBILITY_MATRIX.md). Acceptance is pending review.
