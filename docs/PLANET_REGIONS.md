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

## In-game editor

Mark the complete perimeter of each region with the in-game region tool.
Choose separate perimeters with no shared *block columns*: edges may be
immediately adjacent, but two regions cannot own the same column.

1. `/adminplanet regiontool select spawn` — start marking the first outline by clicking blocks.
2. `/adminplanet regiontool select forest` — mark another outline.
3. `/adminplanet regiontool starting spawn` — designate the starting region.
4. `/adminplanet regiontool link spawn forest` — allow unlocking forest from spawn.
5. `/adminplanet regiontool verify` — validate each contour and the region graph.
6. `/adminplanet regiontool visualize` — toggle a private colored preview.
   - Different pastel-colored particle outlines represent the marked region perimeters.
   - **Gold** particles indicate a physically touching boundary with a configured unlock link (in either direction).
   - **Red** particles indicate a physically touching boundary without an unlock link.
   - Large floating `TextDisplay` labels identify regions; the starting region is marked `[START]`.
   - The preview works while an outline is incomplete, but `verify` still requires valid geometry and links.
   - Particles follow the editor's Y level so they can be inspected at any height; text labels are anchored above the selected terrain.
   - Visualizations are visible **only to the editor** and automatically stop on logout, world change, clear, or plugin disable.
7. `/adminplanet regiontool export` — upload JSON to pastes.dev.
8. `/adminplanet regiontool clear` — restore original blocks and close the session.

The editor converts each closed perimeter to **owned interior columns**, including
the perimeter. The export produces a `regions` JSON object for
`planet_config.json`, for example:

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

The above is illustrative **region configuration only**. The actual JSON is
nested inside the existing `planet_config.json` and has to describe your
authored world. Exported `columns` are intentionally explicit; no polygon
interpretation is required at runtime. You can add target-region `requirements`
using the existing `ActionRequirement` JSON format, before loading the template.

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
- Verify region editor commands and export JSON on the target server.
- Test disjoint corners, narrow passages, locked holes, and multi-region unlocks.
- Test full persistence/reload and remote data propagation.
- Add template-specific region layouts, with target requirements.
- Verify all legacy level-dependent interactions and remove unused sequential
  level-upgrade code once the new region UI replaces it.
