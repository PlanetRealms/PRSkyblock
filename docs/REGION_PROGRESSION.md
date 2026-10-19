# Planet region labels and progression
The PRRegionTool export is saved as `planet/worlds/<template>/planet_regions.json`.
Each region supports `displayName` as a MiniMessage string (legacy `name`
remains supported) and `borderText` as another MiniMessage string with a
`<region>` placeholder that inserts the fully styled display name. Old exports
with no additional fields default to the region ID and
`<yellow><bold><region><newline><gray>Click to open menu`.

Per-player TextDisplays and Interactions appear on the closest actual boundary
shared with a locked region and follow the player's Y. Region state changes
remove all old label entities, rebuild the border, and create new labels as
appropriate. A renderer tick also detects external region ownership changes
and refreshes rather than leaving stale markers on screen.

Locking a region revokes its unlock state, not the ability to purchase it
again. Dependent regions that become unreachable are also revoked so all
remaining unlocked regions can be reached through the directed graph.

Test: unlock/lock, old label removal, multiple players at different Y,
MiniMessage gradients, commands, restart/persistence and remote updates.
