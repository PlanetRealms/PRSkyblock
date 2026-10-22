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


## Configurable region requirements GUI

`PlanetRegionUnlockGUI` uses the shared `ConfigChestGUI` system. Edit
`guis/planet_region_unlock.json` for the title, background pattern, item
materials/names/lores, and all named button slots. The named buttons are:

- `status_unlocked`, `status_in_progress`, `status_locked`: shared
  status-item templates with their own configurable slots. Per-region
  `lockStatusItems` have been removed.
- `requirement_met` / `requirement_unmet`: templates for requirements.
- `previous_page` / `next_page`: shown only when a page exists.
- `unlock_available` / `unlock_locked` / `unlock_complete`: the purchase
  button for each region state.

Requirement slots are the `0` (free) cells in the pattern, excluding
configured status, navigation, and unlock-button slots. Page capacity follows
those free cells automatically: the default layout provides 36 slots.
A filler item may be bound to `1` through `buttonMappings`.

Templates support `<region>` (styled region display name), `<index>`,
`<progress>` (overall percent), and all usual requirement placeholders
such as `<requirement_1>` and `<requirements_progress:1,2>`. Each
requirement item additionally supports `<requirement>` (description),
`<requirement_index>`, `<requirement_progress>` and
`<requirement_status>`.

Border label text comes from `memberBorderHologramText` and
`visitorBorderHologramText` in each region file (MiniMessage; both support
`<region>`). The legacy `borderHologramText` is accepted as a member-text
fallback by the adapter, but bundled configs use the explicit fields.

The label is now a detached, **packet-only** TextDisplay, using the same
ProtocolLib/native-metadata approach as `PacketItemDisplay`. No Bukkit
TextDisplay entity is spawned. It renders in front of the wall, 0.75 blocks
into unlocked territory, using center billboard rotation so the label follows the viewer's camera,
just like the earlier region labels. Switching edges only changes the
position; it does not respawn a display for orientation changes.
Position updates every five ticks follow the player's Y using relative entity
movement packets; very large moves resynchronize with a destroy/spawn pair.

Requirement progress is calculated once per region every 20 ticks (one second).
Only changed Adventure components send metadata updates to affected viewers.
Members receive the live requirements text and the separate Bukkit Interaction
hitbox, which opens the GUI. Visitors receive their visitor message, with **no
Interaction**. Menu access is restricted at its opening points (the border
Interaction and Planet Regions), not inside the purchase GUI. Membership
changes recreate the role-appropriate marker; chunk loads/unloads invalidate
fake entity state so it can be sent again on the next update.

### Outstanding work

The current GUI still restricts purchasing to a locally loaded planet.
The cross-server unlock RPC marked FIXME is a separate change and needs
server-side permission/requirement validation on the host before enabling it.


### Packet label / GUI regression checklist

- With an island member and a visitor at the same boundary, verify the two
  configured text formats; only the member should be able to open the menu.
- Fly and fall next to the wall; verify text stays ahead of the border while
  facing the player's camera, and the clickable hitbox follows Y.
- Move around a corner and verify the label keeps facing the viewer without
  unnecessarily respawning. Cross a chunk boundary and fly more than 8 blocks
  vertically in one update interval; the fake display must remain visible.
- Modify a requirement while standing at the border: the member's text should
  update within one second without duplicate labels or blinking.
- Unlock a region, lock it, remove membership and leave the world; verify
  proper packet cleanup and absence of lingering Interactions.
- Customize the three GUI status-item appearances/slots through
  `planet_region_unlock.json` and verify pagination still avoids them.

**Note:** Build and in-game verification are required for ProtocolLib relative
movement on the deployed Paper/ProtocolLib versions.


## Regions and upgrades menus (October 22, 2026)

`/planet upgrades` now shows only the seven non-region upgrades. Its
`guis/planet_upgrades.json` default is a compact three-row layout.

`/planet regions` opens `PlanetRegionsGUI`, controlled by
`guis/planet_regions.json`. The starting region occupies the center of the
available area, and further regions are laid out in breadth-first unlock
order, extending outward by Manhattan distance. The three `region_*`
templates control unlocked, in-progress, and locked appearances. A large
progression graph paginates instead of overflowing. Back-navigation will be
handled by the separate button-mapping actions feature.

### Each region selects its own detail GUI

Region files now support `guiConfig`, the name of a registered
`GUIConfigManager` menu. For example:

```json
"guiConfig": "regions/planet_region_second"
```

The default falls back to `planet_region_unlock` for existing region files.
Bundled `first` and `second` use completely separate, editable configs:
`guis/regions/planet_region_first.json` and
`guis/regions/planet_region_second.json`.

The GUI manager now supports nested folders. Every JSON file is loaded
recursively, and its key is the path relative to `guis/`, without `.json`.
For example, `guis/regions/custom.json` is referenced as
`"guiConfig": "regions/custom"`. Custom JSON files use `GUIConfig` by
default and do not need registration. Register bundled defaults in
`GUIConfigManager.DEFAULT_FILES` so they are extracted from the JAR.

Existing customized flat `planet_region_first.json` and
`planet_region_second.json` files are moved to `regions/` on load
(unless the nested target already exists); their contents are preserved.
Legacy unqualified GUI names still resolve when there is only one matching
file name. If several folders contain the same name, use the qualified path.
When saving, each GUI returns to its original subfolder.

Each style can define `requirement_1`, `requirement_2`, etc., to place a
specific requirement directly in one or more configured slots. Optionally
define `requirement_1_met` and `requirement_1_unmet` for state-specific
styles. Any requirement without a specific item uses the existing
`requirement_met` / `requirement_unmet` auto-layout and pagination. Named
requirement slots are excluded from auto-placement. The full set of
requirements is always validated at purchase; styling does not skip them.

Per-requirement placeholders:

- `<requirement>`: the formatted description according to its completion state.
- `<requirement_index>`: 1-based index in the region's requirements array.
- `<requirement_progress>`: percentage complete for that requirement.
- `<requirement_status>`: colored completion status.
- `<requirement_current>`: current amount reported by the requirement.
- `<requirement_target>`: target bank balance for a
  `PLANET_BANK_BALANCE` requirement.

The bundled second-region layout places hunting at slot 20, mining at 24,
and the Planet Bank funding card at slot 40. The bank card presents actual
current and required balances separately rather than burying the funding goal
among ordinary tasks. Changing the bank balance requirement in the region
config still controls the purchase amount/check; this menu is presentation-only.

Back-navigation buttons are intentionally not included; the upcoming
button-mapping actions feature will handle navigation. Existing `status_*`,
`unlock_*` and pagination templates remain configurable in each region style.

### GUI test checklist

- Open both `/planet upgrades` and `/planet regions`; verify the former
  has no region icons and the latter begins from the starting region at center.
- Unlock the second region, revisit the overview, and verify its status changes.
- Open both region detail layouts and check title/slots/fillers/pagination.
- Change the Bank balance; verify the funding card shows updated values and
  the original purchase requirement still blocks insufficient funds.
- Add a third region with a new `guiConfig` or the default fallback.
- Test longer or branching progression graphs and the overview page controls.
- Test GUI resource extraction and server startup on a clean data folder.

No Gradle build or in-game test was performed through the GitHub connector.
