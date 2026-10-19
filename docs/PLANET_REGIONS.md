# Planet regions and upgrade presentation

The standalone PRRegionTool JSON export is stored in `planet/worlds/<template>/planet_regions.json`.
The required structure stays `startingRegion`, `regions`, `columns`, `unlocks` and
`requirements`. Columns are owned exclusively; only a connected unlocked region can
open another. The server does not depend on PRRegionTool.

## Optional per-region upgrade fields

Each region may additionally specify:
- `name` – human-friendly text shown above the connected border and in the GUI.
- `statusItems` – legacy `UNLOCKED`, `IN_PROGRESS` and `LOCKED` ConfigItemBuilder items.
  Lore supports `<region>`, `<requirement_1>`, `<requirements_progress:1,2>`.
- `progressRequirements` – 1-based indexes of tracked requirements.
- `progressIntervals` – percentage thresholds (default 25/50/75/100).
- `actionsForInitiator` and `actionsForMembers` – actions run on successful unlock.

The `requirements` array accepts both plain ActionRequirement objects (as produced by
PRRegionTool) and the legacy envelope `{"requirement": {...}, "thresholdMessage": "..."}`.
Missing optional fields have sensible defaults, so exports can be pasted unchanged.
The provided "second" region imports the old first level upgrade's tasks, milestones,
and bank purchase action as an example. Its objective values now match the descriptions.

## Border rendering and click interaction

`planet_config.json` has optional `borderModel` (default
`planetrealms_border:boundary_shadow`), used as the PAPER item model on all panels.
Visual border panels are ProtocolLib packet-only ItemDisplays and do not tick as
world entities. One small Bukkit TextDisplay + Interaction pair is used per
currently reachable locked region; it opens the dedicated requirement GUI on
right-click. The markers are disposed when a planet unloads or its border changes.

Only planet members may unlock. The server rechecks the requirements and directed
progression immediately before mutating saved unlocked regions; all other upgrades
still use their existing workflow.

**Runtime validation:** Use Paper 1.21.11 / Java 25 and a ProtocolLib build that
supports that protocol. Verify packet metadata display, show/hide on player movement,
region label clicks, milestone actions, progress updates and reload/unload cleanup.

Packet-only ItemDisplay metadata is version sensitive; validate all transformation
indexes against the deployed Minecraft server and ProtocolLib binary before release.
