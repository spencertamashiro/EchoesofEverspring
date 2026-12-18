---
name: everspring-mod-integration
description: "Add, bump or remove a third-party mod in the TentativeRPG / Echoes of Everspring project, or merge one of its standalone sandbox mods into the single JAR. Use whenever a task touches mods.lock.json, a dependency block in build.gradle or neoforge.mods.toml, a compat adapter, a new third-party import or mixin, a new resource namespace, or asks to fold another local mod project into this one."
---

# Everspring mod integration

This project builds one NeoForge mod. Every third-party mod and every merged system is declared in `mods.lock.json` at the repository root. The build resolves dependencies from that file and fails when the code drifts from it.

The procedure is in `docs/development/MOD_INTEGRATION.md`. Read it before editing; it has two checklists:

- **Procedure A** adds, bumps or removes a third-party mod.
- **Procedure B** merges a sandbox mod into the JAR.

`AGENTS.md` §4 holds the binding rules and `docs/decisions/0004-mod-integration-standard.md` lists the known deviations and the questions still open for the owners.

## Rules that are easy to get wrong

- Pin a mod in `mods.lock.json` only. Never write a mod coordinate in a Gradle file.
- Take `modId`, `sha512`, the license string and the required dependencies from `gradlew modLockReport`. Do not write them from memory. Compare the hash with the host's published value.
- Lock every mod the new one requires, including ones that arrive through a Maven POM.
- Put new third-party imports in `dev.tentativerpg.compat.<modid>` and list that package in the entry's `allowedIn`.
- Keep a merged sandbox's content namespace. Give its packets the `tentativerpg` namespace. Declare its old mod ID `incompatible`.
- Do not edit a sandbox project while merging from it.
- Do not resolve an open question from decision 0004 as a side effect. Ask the owner or write a decision record.

## Commands

On Windows use `gradlew.bat`.

```
gradlew modLockReport        # read mod ID, hash, license and requirements from the resolved JARs
gradlew verifyModLock        # check resolved JARs against the lock
gradlew build                # compile, unit tests including ModLockTest, verifyModLock
gradlew runGameTestServer    # GameTests on a headless server
gradlew runServer            # dedicated dev server boot
gradlew runClient            # dev client
```

A failing `ModLockTest` names the file and the rule. Fix the code or the lock so they agree. Do not weaken the test, add a package to `allowedIn` to silence it, or add a `clientBridges` entry without a dist guard in the code.

## Reporting

Record only what you ran: dated rows in `docs/COMPATIBILITY_MATRIX.md`, an entry in `UPDATES.md`, and the AGENTS.md §8 summary (a) to (f). A check you did not run is reported as not run.
