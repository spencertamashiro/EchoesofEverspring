# Test planning and evidence

`gradlew build` runs the unit tests inside FML and the mod-lock checks. `gradlew runGameTestServer` runs the GameTests on a headless server. Observed results, including failed and not-run checks, are in the [compatibility matrix](../COMPATIBILITY_MATRIX.md). The gameplay coverage listed below does not exist yet; the present tests cover the merged prototypes.

| Layer | Location/evidence | Required coverage |
|---|---|---|
| Architecture | `src/test/java/dev/echoesofeverspring/architecture/ModLockTest.java`, `gradlew verifyModLock` | Code, `neoforge.mods.toml`, build files and resources agree with `mods.lock.json`; resolved mod JARs match their hashes |
| Pure unit tests | `src/test/java/`, `src/test/resources/` | 49-SP scarcity, prerequisites/exclusivity, armor identity, modifier caps, proc guards, idempotent transactions |
| Loader integration | Source set selected by actual MDK | Registration, serialization, resource validation and optional-mod absence |
| Multiplayer | Dated reports in this directory | Two isolated players, reconnect, death, dimension changes, restart and migrations |
| Dedicated server | Dated reports in this directory | Headless startup without client classes; server authority and malformed request rejection |
| Third-party POC | `../compat-tests/` | Exact pinned group, client/server boot, event interactions, permission evidence |
| Mod release | Dated reports in this directory | Mod build, upgrade and save preservation checks |

Record command, pinned versions, date, environment, expected behavior, observed result and evidence path. Do not commit private logs or local game worlds. Failed and not-run checks remain visible; a checklist is not a passing test.
