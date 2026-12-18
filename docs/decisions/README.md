# Architecture decisions

Copy `TEMPLATE.md` into `NNNN-short-title.md` for a specific proposal. Include status, evidence, alternatives, consequences and validation. Acceptance must be explicit; a file's presence is not approval.

| Record | Subject | Status |
| --- | --- | --- |
| [0001](0001-prototype-platform.md) | Platform, package and mod ID for the NPC and tooltip integration | Proposed. Implemented. |
| [0002](0002-rpg-series-skill-playtest.md) | RPG Series skill-tree playtest integration | Implemented for the combined development instance. Not accepted. |
| [0003](0003-support-mod-consolidation.md) | Fold the Void, MinecraftFx and GUI skin into the JAR | Proposed. Implemented, not reviewed. |
| [0004](0004-mod-integration-standard.md) | One lock file and one procedure for mod integration | Proposed. Implemented, not reviewed. |

**No record is accepted yet.** The code implements all four, but none is approved design. When a record conflicts with AGENTS.md, a design document or a new requirement, flag the conflict; do not treat the record or the code as settled.

Decisions still needed: mixed-armor rules; world and dimension topology; combat owner; persistence and networking contracts; and the open questions listed in 0004. Separate decisions so unrelated work can proceed.
