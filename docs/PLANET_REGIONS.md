# Region progression

The active planet area is the union of the planet's unlocked region IDs.
A planet's displayed level is simply the number of unlocked regions.

## Creating regions

Create X/Z region outlines on a separate Paper server using the standalone
[PRRegionTool](https://github.com/PlanetRealms/PRRegionTool). PRSkyblock does
not require the editor plugin at runtime.

Use `/planetregion wand`, `select`, `starting`, `allow`, `visualize`,
`verify`, and `export`. Copy the exported JSON into the `regions` field
of the matching template's `planet_config.json`.

Example **shape only** (the coordinates below are intentionally tiny):

```json
{
  "regions": {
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
}
```

- `columns` contains **all filled X/Z columns owned by a region**, not just
  border markers. PRRegionTool performs the fill before export.
- Every column belongs to at most one region. Physical adjacency is inferred
  from cardinally touching columns, never by distance or diagonal contact.
- `unlocks` is a directed gameplay rule. A source can unlock only actual
  neighboring regions, and every region must be reachable from the starting
  region via permitted links.
- `requirements` belongs to the **target** region. It uses PRSkyblock's
  existing `ActionRequirement` JSON definitions.
- The server independently validates ownership, region connectivity, unlock
  adjacency, progression reachability, and duplicate columns at template
  loading. Invalid configs fail loading rather than silently grant land.

## Admin testing

Stand inside a loaded planet world:

```text
/adminplanet region unlock forest
/adminplanet region unlock forest false
/adminplanet region unlock forest true
```

The optional boolean bypasses **requirements only**. It never bypasses
directed unlock links or adjacency.

Once unlocked, the region ID is stored in `PlanetData` and synchronized
to remote snapshots. The effective boundary is rebuilt and the existing
Deep Tint renderer refreshes. No world chunks, schematics, or region definitions
are modified by a region unlock.

## Border behavior and performance

- Ownership is represented by an immutable bitset of exact X/Z columns.
- Shared edges between unlocked regions disappear from the rendered wall.
- The generated outline supports multiple loops, including locked inner holes.
- Rendering uses smoothed segments and retains its pre-existing distance
  culling and shared displays.
- Movement and teleport collision check exact columns, so visual smoothing
  cannot grant access to a neighboring locked region.
- Expensive union and outline construction happens on an unlock, **not**
  during player movement.
- The planet level is derived from `unlockedRegions.size()`; no sequential
  level-upgrade currency or parallel level counter is persisted.
- Existing non-region upgrades remain separate.

## Default template

The bundled default template uses its formerly configured starting border as
the single `spawn` region. Additional regions were deliberately **not invented**.
To test progression, export a real multi-region layout using PRRegionTool.

The former sequential size-upgrade UI items are suppressed. A dedicated region
unlock menu can be introduced once the region gameplay and requirements are
verified.

## Verification

Run `./gradlew test` and `./gradlew build` with the required Java 25
toolchain and local dependencies, then check persistence across world reloads,
near-wall movement, teleports, concave holes, and region unlocks with players
online. Geometry and JSON-loading regression tests are included in this PR.

No compatibility migration from stored numeric planet size levels is provided.
