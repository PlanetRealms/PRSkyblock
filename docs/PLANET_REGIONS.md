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
Visual border panels are ProtocolLib `SPAWN_ENTITY` / `ENTITY_METADATA`
packet-only ItemDisplays and do not tick as world entities. Each nearby player receives their own Bukkit TextDisplay +
Interaction pair for each reachable locked-region boundary. X/Z follows the
nearest **actual shared edge** between the unlocked and locked regions, while
the Y is updated every border tick from that player's current height. This
allows two players at different Y levels to see and click their own marker
without a shared entity jumping between them. The marker opens the region
requirements GUI on right-click and is removed when the player walks away,
changes worlds, disconnects, or the planet border is rebuilt.

Only planet members may unlock. The server rechecks the requirements and directed
progression immediately before mutating saved unlocked regions; all other upgrades
still use their existing workflow.

**Runtime validation:** Use Paper 1.21.11 / Java 25 and a ProtocolLib build that
supports that protocol. Verify packet metadata display, show/hide on player movement,
region label clicks, milestone actions, progress updates and reload/unload cleanup.

Packet-only ItemDisplay metadata is version sensitive. The renderer obtains
metadata directly from the configured detached Bukkit entity, wraps the original
native `DataValue` handles with ProtocolLib `WrappedDataValue`, and never guesses
metadata indexes or serializers. Verify rendering on the deployed server.

## Packet display visibility fix (October 19, 2026)

The initial packet implementation manually guessed metadata indexes and JOML
serializers. On Paper 1.21.11 this can result in invisible client-side displays
even though collision continues to work independently.

`PacketItemDisplay` calls `World.createEntity(..., ItemDisplay.class)`
(which **does not spawn** an entity) and configures it through the Bukkit display
API. It builds both the spawn and metadata packets with ProtocolLib's
`PacketContainer` APIs. Crucially, `ENTITY_METADATA` receives `WrappedDataValue`
instances wrapping the detached entity's **actual native DataValue handles**,
not manually assigned indexes or guessed serializers. This retains the visibility
fix without importing the NMS `ClientboundAddEntityPacket` /
`ClientboundSetEntityDataPacket` types. No border panel is registered in the
world, persisted, or ticked.

`PlanetBorderEffects` also invalidates the corresponding viewer's cached
visibility on Paper's `PlayerChunkLoadEvent` / `PlayerChunkUnloadEvent`,
so the normal render tick can resend displays after the client receives a
chunk. The first renderer packet error per planet is logged with its stack
trace rather than silently losing the border.

The released ProtocolLib 5.4.0 lists support only through 1.21.8. For a
1.21.11 server use a ProtocolLib development build explicitly supporting
1.21.11 or a newer compatible release. **Still requires a Java 25 build and
live player test**; commits alone cannot confirm client rendering.

## Region marker height-following verification

Test with two players standing by the same locked edge at different Y levels:
each player should see their own locked-region label near eye level and
click the corresponding hitbox. Fly up/down and walk along the edge: both
label and hitbox should follow the player while staying on the actual shared
X/Z boundary. Move farther than 28 blocks from the edge or leave the planet:
the player's markers should be cleaned up. Unlock the region: its old locked
marker should disappear after the border refresh.
