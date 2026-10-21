# Planet region labels and progression
The PRRegionTool export is saved as `planet/worlds/<template>/planet_regions.json`.
Each region supports `displayName` as a MiniMessage string (legacy `name`
remains supported) and `borderHologram` as another MiniMessage string with a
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

## Admin commands

- `/adminplanet region info`: shows all unlocked and locked regions on the
  planet the admin is currently visiting, with region IDs, display names,
  availability, and outgoing unlock links.
- `/adminplanet region info <player>`: shows the planet associated with the
  named player, including planets that must be loaded from persistent data.
- `/adminplanet region unlock <id>`: unlocks the next eligible region without
  requiring player progression goals; use `false` as the third argument to
  explicitly enforce normal requirements.
- `/adminplanet region lock <id>`: revokes that region's unlock. If downstream
  regions become unreachable, those are revoked as well; alternate progression
  paths keep their unlocked descendants. The starting region is protected.

Region locks do not create a ban or blacklist. Regions can be unlocked later
via either normal gameplay or the admin unlock command. The new border is
applied after every state change; players caught outside it by a lock are
moved to their planet home when that location remains inside the new border.

## Test checklist

- With two players at different heights, open the border menu, unlock a
  region, and verify both viewers' old TextDisplay/Interaction pairs disappear.
- Test per-region MiniMessage gradients in `displayName` and customized
  `borderHologram` with the `<region>` placeholder.
- Unlock a region without satisfying goals using the admin command; confirm
  that the `false` variant enforces requirements.
- Lock a non-starting unlocked region, including one with unlocked descendants,
  and verify revocation, border, the member teleport, persistence, and eventual
  re-unlocking after prerequisites are restored.
- Run both forms of `region info`, including an offline target, and compare
  statuses with `planet_regions.json` and saved unlocked regions.


## Border collision: falling and sliding (October 19, 2026)

The normal collision path now cancels only **outward horizontal velocity**.
It does not apply any inward push. It preserves the player's vertical motion
(Y), and skips `setVelocity` entirely while airborne, because Bukkit emits an
XYZ velocity packet that can repeatedly resynchronize the client's falling
speed. When grounded, outbound velocity is projected out along the attempted
wall normal, at most once per 5 ticks. Sideways motion remains.

Minecraft clients also transmit their walked positions directly, so changing
velocity alone cannot enforce region access. Only when an attempted position
crosses an exact region edge does the listener clamp X/Z, preserving the
attempted Y and view direction. The geometric inward clearance has been reduced
from 0.03 to 0.002 block (not a velocity impulse). A player who **starts**
outside the region is recovered to the nearest safe unlocked X/Z position,
preserving Y, while someone moving back inside is allowed through.

Test by running and jumping directly into a wall, holding against it while
falling past it, walking diagonally along it, sprinting at narrow corners and
holes, attempting movement after a region lock, and teleporting into locked
land. Ensure falling speed stays normal, diagonal movement slides smoothly,
and the locked region remains inaccessible.


## Regression fix: persisted region getter (October 19, 2026)

`PlanetData` had a real `unlockedRegions` field and `unlockRegion()` /
`lockRegion()` correctly wrote to it, but it had no `getUnlockedRegions()`
override. The inherited `PlanetUpgradeView.getUnlockedRegions()` always returned
only the starting region (intended for config-only views). Therefore:
- GUI purchases changed the real state, while snapshots and commands still saw
  only the starting region.
- `/adminplanet region lock second` and `lock third` were rejected at the
  argument parser even immediately after a successful unlock.
- The border renderer rebuilt the same locked-region markers, and remote
  snapshots advertised the wrong state.
- Collision geometry could still expand because `PlanetData.getPlanetBorder()`
  already read the backing field directly.

`PlanetData.getUnlockedRegions()` now explicitly overrides the default and
returns `Set.copyOf(this.unlockedRegions)`. All consumers now read the same
immutable snapshot, including lock/unlock validation, region info, GUIs,
remote synchronization and marker refresh.

**In-game regression:** unlock the second and third regions from the border
GUI, confirm their TextDisplays disappear, verify `/adminplanet region info`
reports both as unlocked, then immediately lock each region and confirm
its marker and collision boundary are restored. Confirm the operation remains
reversible after persistence/reload. Build and server execution still required.
