# compat

External-mod adapters with safe classloading boundaries. Core gameplay must not depend on third-party internals.

Every new third-party import goes in `compat/<modid>/` (client code in `client/compat/<modid>/`), and that package is listed in the mod's `allowedIn` in [`mods.lock.json`](../../../../../../mods.lock.json). `ModLockTest` fails on a third-party import anywhere else. Follow Procedure A of the [mod integration standard](../../../../../../docs/development/MOD_INTEGRATION.md).

No adapter exists yet. The FTB Quests, Lodestone and Pufferfish's Skills imports predate this rule and live in `npc/`, `fx/`, `client/fx/`, `client/mixin/` and `skills/`; [decision 0004](../../../../../../docs/decisions/0004-mod-integration-standard.md) lists them as known deviations. See [source conventions](../../../../../README.md) and the [team map](../../../../../../docs/development/TEAM_WORK.md).
