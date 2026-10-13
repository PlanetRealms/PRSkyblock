# Region progression

The active planet area is the union of the planet's unlocked region IDs.
A planet's displayed level is simply the number of unlocked regions.

## Template files

Each planet template keeps its normal settings and region layout separate:

```text
planet/worlds/<template>/
├── planet_config.json
└── planet_regions.json
```

`planet_config.json` contains the regular planet settings.
`planet_regions.json` contains only the region layout.

## Creating regions

Create X/Z region outlines on a separate Paper server using the standalone
[PRRegionTool](https://github.com/PlanetRealms/PRRegionTool). PRSkyblock does
not require the editor plugin at runtime.

Use the editor's export command and paste the exported JSON **directly** into
`planet_regions.json`. No wrapper property or manual conversion is required.

Example **shape only**:

```json
{
  "startingRegion": "spawn",
  "regions": {
    "spawn": {
      "columns": [[0,0], [0,1], [1,0], [1,1]],
      "unlocks": ["forest"],
      "requirements": []
    },
    "forest": {
      "columns": [[2,0], [2,1]],
      "unlocks": [],
      "requirements": []
    }
  }
}
```

- `columns` contains **all filled X/Z columns owned by a region**, not just
  border markers. PRRegionTool performs the fill before export.
- Every column belongs to at most one region. Physical adjacency is inferred
  from cardinally touching columns, never by distance or diagonal contact.
- `unlocks` is a directed gameplay rule. A source can unlock only an actual
  neighboring region, and every region must be reachable from the starting
  region via permitted links.
- `requirements` belongs to the **target** region and uses PRSkyblock's
  existing `ActionRequirement` JSON definitions.
- The server validates ownership, connectivity, unlock adjacency, progression
  reachability, and duplicate columns while the template loads.

Keeping the region export in its own file avoids making
`planet_config.json` enormous as layouts grow.

## Admin testing

Stand inside a loaded planet world:

```text
/adminplanet region unlock <region>
/adminplanet region unlock <region> true
/adminplanet region lock <region>
```

Both region arguments autocomplete valid targets. Unlock suggestions contain
regions reachable from the current unlocked frontier. Lock suggestions contain
only regions that can be removed without stranding another unlocked region.
The starting region can never be locked.

The optional unlock boolean bypasses **requirements only**. It never bypasses
the directed unlock graph or adjacency.

Once the set changes, the region IDs are stored in `PlanetData`, synchronized
to remote snapshots, and the effective collision/render boundary is rebuilt.
No world chunks, schematics, or region definitions are modified.

## Border behavior and performance

- Ownership is represented by an immutable bitset of exact X/Z columns.
- Shared edges between unlocked regions disappear from the rendered wall.
- The generated outline supports multiple loops, including locked inner holes.
- Rendering uses smoothed segments and retains distance culling and shared
  displays.
- Movement and teleport collision use exact ownership, so visual smoothing
  cannot grant access to a neighboring locked region.
- On collision, outward horizontal velocity is removed and replaced with only
  a tiny inward component. Tangential and vertical velocity are preserved,
  preventing wall boosting while avoiding the old falling slowdown.
- Expensive union and outline construction happens on an unlock or lock,
  **not** during player movement.
- The planet level is derived from `unlockedRegions.size()`; no sequential
  level-upgrade currency or parallel level counter is persisted.
- Existing non-region upgrades remain separate.

## Verification

Run `./gradlew test` and `./gradlew build` with the required Java 25
toolchain and local dependencies, then check persistence across world reloads,
near-wall movement, falling along borders, narrow passages, teleports, concave
holes, unlocks, locks, and autocomplete with players online.

No compatibility migration from stored numeric planet size levels is provided.
