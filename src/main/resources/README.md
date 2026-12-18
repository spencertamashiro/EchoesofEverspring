# Runtime resources

`assets/echoesofeverspring/` holds original client assets under the mod's own namespace. `data/echoesofeverspring/` holds server datapack content. New content uses this namespace.

The merged systems keep the namespaces of their old standalone mods: `rpgtestingnpc`, `everspring_skills`, `voidworld`, `minecraftfx` and `everspring_gui`. Saved worlds and authored content hold those IDs, so do not rename them. `data/minecraft/` and `data/skill_tree_rpgs/` are small overlays on vanilla tags and on a pinned third-party mod. The `namespaces` section of [`mods.lock.json`](../../../mods.lock.json) names the owner of every namespace, and `ModLockTest` fails when a namespace directory appears here without an entry. See the [mod integration standard](../../../docs/development/MOD_INTEGRATION.md).

`META-INF/` holds `neoforge.mods.toml` and the license and attribution notices of imported code and art. The dependency blocks in `neoforge.mods.toml` must match the lock.

The empty directories under `assets/echoesofeverspring/` and `data/echoesofeverspring/` (`blockstates`, `models`, `textures/block`, `recipe`, `loot_table`, `tags`, `damage_type`, `advancement` and the like) are reservations, not loaded content. Validate version-specific formats against the pinned build when adding files. Custom skills, quests or regions need explicit schemas, loaders, reload validation and synchronization before custom resource directories are added.
