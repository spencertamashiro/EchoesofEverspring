# Integration proof-of-concept reports

No per-mod report exists yet. The mods now in [`mods.lock.json`](../../mods.lock.json) were tried as groups; their observed results are the dated rows of the [compatibility matrix](../COMPATIBILITY_MATRIX.md). None has a recorded multiplayer or pack-install test.

For each newly adopted release, follow Procedure A of the [mod integration standard](../development/MOD_INTEGRATION.md) and add `<modid>-<version>.md` here from the [report template](../MOD_COMPATIBILITY_RESEARCH.md#poc-test-template). Keep new code behind `compat/<modid>/`; use an isolated branch or sandbox for trials. Record legal and file eligibility separately from observed client, dedicated-server and multiplayer results.
