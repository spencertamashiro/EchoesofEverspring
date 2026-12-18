# The Void: rendering contract

Carried over from the standalone Void World project. Classes named here live in `dev.echoesofeverspring.client.voidworld` (sky, floor, atmosphere) and `dev.echoesofeverspring.world.voidworld` (dimension ids, floor block, travel). See [the support-mod guide](SUPPORT_MODS.md) for commands and IDs.

This is for anyone building boss fights, effects or entities that will run in the Void. It says what the dimension
draws, when it draws it, and what it promises to leave alone.

## Where everything is drawn

The Void's whole environment is drawn in **one place: the sky pass**. The game draws the sky first, before any
terrain, entity, block entity, particle or weather. `VoidSkyEffects.renderSky` draws, back to front:

1. the painted dome (sky above, its reflection in the water below), turning once per 24 000 ticks
2. about 380 live stars and their reflections
3. the black hole on the northern horizon (shadow, accretion disk, lensed arcs) and its reflection, fixed to the
   world
4. the horizon band (mist, distant monoliths, waterline), fixed to the world
5. the floor pass, out to 48–64 blocks from the camera:
   - light glinting on the water
   - contact shadows under entities
   - ripples where things walk or land

During all of it, depth writes, depth test and back-face culling are all **off**.

On exit the GL state is what vanilla's own sky leaves:

- blend off, with the default blend function
- depth test and depth writes on
- culling on
- shader colour white

## What that guarantees

- **Nothing in the environment hides, clips or sorts against your content.** It writes no depth, and everything you
  draw comes after it, so your geometry, particles and translucent effects always land on top.
- **The environment does not use the particle engine, the entity list, or chunk meshes.** It takes no particle
  budget and adds no entities. The floor block is invisible (`RenderShape.INVISIBLE`), so it never enters a chunk mesh.
- **No fog inside 64 blocks.** Fog is one global setting that also fades entities and particles. In the Void, terrain
  fog starts no closer than 64 blocks. If the render distance is too short for that, it starts 8 blocks before the
  render distance. It only melts the edge of the loaded world into the horizon mist (`FogProfile`). Towards the black
  hole the backdrop is brighter than the mist, so anything at the very edge of the render distance shows there as a
  dark mist-coloured silhouette rather than vanishing.
- **Full-bright stays full-bright.** The lightmap adds a neutral grey ambient by a screen blend (`VoidLightmap`):
  - unlit things rise to about 0.30
  - fully lit (and emissive, light 15) things stay exactly 1
  - colours keep their hue
  
  The player's gamma, Night Vision and Darkness still apply on top, as everywhere.
- **Vanilla's own overrides still win.** The Void steps aside and shows vanilla behaviour in these cases:
  - Blindness or Darkness
  - camera inside lava, powder snow or water
  - a boss bar with `CREATE_WORLD_FOG`
  
  In those cases the sky is not drawn and vanilla fog applies. A boss bar with `DARKEN_SCREEN` darkens the fog colour
  and the ambient light the way vanilla would.
- **Music is cleared at the highest priority** (`SelectMusicEvent`). Any later listener, such as a boss fight's
  soundtrack, can still set its own track.

## Things to know when building a fight

| | |
|---|---|
| Dimension key | `VoidDimension.LEVEL` (`voidworld:the_void`); test with `VoidDimension.is(level)` |
| Floor | block layer at y = 64 (`VoidDimension.FLOOR_LAYER_Y`), surface at y = 65.0 (`FLOOR_TOP`); infinite in x and z |
| Floor block | full collision; empty outline shape, so players cannot target it to place blocks or start breaking it; projectiles stick in it; unbreakable, no loot, wither and dragon immune; no particles of its own (landing, sprinting, hit, break, or `block`/`dust_pillar` particles other code spawns from it) |
| No sky light | `has_skylight` false: light comes only from blocks and the ambient above. Vanilla entity shadows need sky light, so the Void draws its own contact shadows. |
| Time | `fixed_time` 18000; the black hole's disk animates on the shared game time, so every player sees the same frame |
| Spawning | none: biome has no spawners, `monster_spawn_light_level` 0, `natural` false |

**Marks on the water.** Entities leave a contact shadow when they are less than 6 blocks above the water, and leave
ripples when they walk, land or stand on it. These entities leave no marks:

- invisible entities
- spectators
- the camera's own body in first person
- projectiles (no shadow)
- anything in the entity tag `voidworld:no_floor_marks`

That tag already contains the display entities, `marker`, `interaction`, `area_effect_cloud` and `lightning_bolt`.
Add your own helper entities to it (for example hit-boxes or effect anchors) from your datapack with
`"replace": false`.

**The black hole.** It sits on the horizon due north (`BlackHole.AZIMUTH`, -z) like a rising moon. Its shadow is
centred 3 degrees above the horizon (`BlackHole.ELEVATION`; `BlackHole.direction()` gives the world direction), so the
disk lies along the horizon and the lower part of the shadow is sunk behind the water. Seen from the floor it is about
77 degrees wide and 28 high, its reflection as large again below. It is fixed in the world, not turning with the dome,
so it works as a landmark and a fixed backdrop for an arena: a boss placed north of the players stands against it, at
eye level, in front of the shadow or the bright disk. It has no schedule and no events; the disk loops every `BlackHole.LOOP_TICKS` (128) ticks.
Near the camera, glints on the water are brighter on the path towards it (`VoidFloorRenderer.PATH_STRENGTH`).

## Known limits

- **Only the sky is reflected.** Entities, blocks and effects have no mirror image in the water. Real reflections
  would mean drawing the scene twice, which conflicts with keeping heavy fights cheap. Contact shadows and ripples
  carry the "standing on water" read instead.
- **Fabulous graphics and shader packs have not been tested.** The sky pass is the same in Fabulous, but shader packs
  usually replace sky rendering entirely and may skip it.
- **The floor pass is drawn behind everything.** Something below the water surface (only reachable in spectator)
  would wrongly show the floor pass on top of it. The floor pass is skipped while the camera is at or below the
  surface.

## Capture harness

The standalone project's screenshot harness (`runCaptureClient`) was not merged. Visual changes to the Void are still checked there.
