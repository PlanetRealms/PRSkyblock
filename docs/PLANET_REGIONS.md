# Planet regions (draft integration)

This PR is stacked on the optimized border work in #233.

## Model

- A planet template owns an immutable `PlanetRegions` map.
- Each region owns X/Z block columns **exclusively**; overlaps are rejected.
- Two regions are physically adjacent only when they have cardinally adjacent columns.
- Directed `unlocks` links determine progression, and are validated against physical adjacency.
- The starting region is unlocked when a new planet is created.
- Player level is the number of unlocked regions.
- Region unlocks rebuild only the active border. The renderer retains its
  proximity system and the Deep Tint resource pack.

## Standalone in-game editor

The region editor is now the **separate `PRRegionTool` Paper plugin**. The
editor can run on a world-building server **without PRSkyblock**. It declares
`PRToolkit` as its plugin dependency and uses no PRSkyblock classes.

Install `PRRegionTool` on your world-building server and use:

```text
/planetregion wand
/planetregion select spawn
  (right-click perimeter blocks with the wand to mark them)
/planetregion select forest
  (mark Forest's perimeter)
/planetregion starting spawn
/planetregion select spawn
/planetregion allow forest
/planetregion visualize
/planetregion verify
/planetregion export
```

Selection never replaces blocks. Left-click with the wand removes a column.
`/planetregion visualize` toggles private pastel perimeter particles,
gold for permitted interfaces, red for blocked interfaces, and large floating
`TextDisplay` labels. The editor validates complete perimeters, ownership,
adjacency and the unlock graph before exporting.

Exports are saved under `plugins/PRRegionTool/exports/` on the **editing
server**, not uploaded to a third-party service. Copy the exported JSON value
into your template's `planet_config.json` under the `regions` key:

```json
{
  "regions": {
    "startingRegion": "spawn",
    "regions": {
      "spawn": {
        "columns": [[0, 0], [0, 1], [1, 0], [1, 1]],
        "unlocks": ["forest"],
        "requirements": []
      },
      "forest": {
        "columns": [[2, 0], [2, 1]],
        "unlocks": [],
        "requirements": []
      }
    }
  }
}
```

This small JSON snippet is a **schema illustration**, not a validated world.
The actual editor exports the filled, complete X/Z columns. Add target-region
`requirements` in PRSkyblock's existing `ActionRequirement` JSON schema.
PRSkyblock independently validates imported regions during template loading.

## Testing

- `/adminplanet region unlock forest false` — check progression links and
  target-region requirements.
- `/adminplanet region unlock forest true` — bypass target requirements,
  **not** region links.
- No regions are loaded for templates that do not contain a `regions` object.
  They still use the old `defaultBorder` until configured.

## Merge checklist

This is a draft feature, not ready to merge:

- Run a full Gradle build with the project's convention plugin.
- Build and test the separate PRRegionTool plugin on the authoring server.
- Verify exported region JSON and validation against PRSkyblock's template loader.
- Test disjoint corners, narrow passages, locked holes, and multi-region unlocks.
- Test full persistence/reload and remote data propagation.
- Add template-specific region layouts, with target requirements.
- Verify all legacy level-dependent interactions and remove unused sequential
  level-upgrade code once the new region UI replaces it.
