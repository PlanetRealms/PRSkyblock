# GUI button slots

The GUI configuration files in `src/main/resources/guis/` support placing the same predefined item in multiple inventory slots.

For any button under `items`, use the existing `slot` property with either a single index or an array:

```json
"deposit": {
  "slot": [11, 12, 13],
  "itemBuilder": {
    "material": "EMERALD",
    "display": "<green>Deposit"
  }
}
```

The same item and click handler are placed at **every** listed slot. Slot indices are zero-based. Existing configurations using `"slot": 12` continue to work.

Additional predefined item placements:

- Each entry in `ranks.json` accepts `"slot": [11, 12]` (or the old single number) for the rank's available, discounted and purchased states. The optional plural key `slots` is accepted as well.
- Leaderboard configurations (`custom_leaderboard.json`, `planet_leaderboard.json`, `player_leaderboard.json`) accept `"ownEntrySlot": [30, 31]` (or a single number). The optional plural key `ownEntrySlots` is accepted as well. The own-entry item, including the no-planet fallback, appears at every configured location.

Dynamic entry layouts such as paginated lists and masked item grids retain their existing slot placement logic.
