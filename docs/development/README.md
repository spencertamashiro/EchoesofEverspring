# Development guide

- [Team workstreams and handoffs](TEAM_WORK.md)
- [Contribution workflow](../../CONTRIBUTING.md)
- [Source layout](../../src/README.md)
- [Decisions](../decisions/README.md)
- [Testing](../testing/README.md)

## Mods and merged systems

- [Mod integration standard](MOD_INTEGRATION.md): how to add, bump or remove a third-party mod and how to merge a sandbox mod. Start here before touching a dependency.
- [`mods.lock.json`](../../mods.lock.json): every pinned third-party mod, every merged module and the platform versions.
- [NPC and tooltip prototypes](PROTOTYPES.md), [NPC authoring](NPC_AUTHORING.md), [tooltip attributes](TOOLTIP_ATTRIBUTES.md)
- [Merged support mods](SUPPORT_MODS.md): the Void, MinecraftFx and the GUI skin. [Void rendering contract](VOID_RENDERING.md)
- [Combined playtest](COMBINED_PLAYTEST.md)

## Status

The build is one NeoForge mod for Minecraft 1.21.1, NeoForge 21.1.265 and Java 21, pinned in `mods.lock.json`. [Decision 0001](../decisions/0001-prototype-platform.md) proposes that platform; it is implemented but not yet accepted. The merged systems are prototypes and support libraries. Observed build, test and launch results are in the [compatibility matrix](../COMPATIBILITY_MATRIX.md).

Next gameplay slice: Warrior armor identity, a deterministic damage and stat snapshot, and server-validated skill state with pure tests.
