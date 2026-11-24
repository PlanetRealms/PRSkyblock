# Configurable region quests

Region requirements still use the existing `Requirement` adapter, `ActionRequirement` progress UI, planet skill statistics, and region completion/reward logic. The array is AND: separate quotas remain separate entries. There is no quest-name switch or second skill counter system.

See [the complete proposal coverage](region-quest-coverage.md), its [machine-readable manifest](region-quest-coverage.json), and the [original proposal](region-quest-proposal.txt). These are implementation drafts: 81 of 138 entries have complete configurations (114 checks); 57 have explicit blockers. Do not deploy a subset as if it implements the final difficulty/progression proposal. All 20 regions now have their available quest requirements configured (Warm Ocean replaces placeholder requirements with 6 completed quest goals across 12 checks; only q06 remains blocked pending conduit frame design). The other 19 regions replace only main requirements. Existing geography, unlock links/costs, daily/weekly challenges, and GUI keys are preserved; the proposal's forced Spawn → Savanna → Desert path is not imposed over the current graph.

## Content authoring

Every new tracked entry needs a stable `id` inside its existing region file. Use a new ID when changing a goal's meaning; reordering entries with the same IDs is safe. These IDs are data, not Java handlers. Ordinary new material/entity/quantity combinations only require JSON changes.

```json
{
  "id": "bake-cakes-v1",
  "requirement": {
    "type": "EVENT_COUNT",
    "event": "ITEM_CRAFT",
    "aggregation": "SUM",
    "amount": 42,
    "filters": {"material": "CAKE"},
    "metDescription": "<green>✔ Craft 42 cakes",
    "notMetDescription": "<red>✘ Craft 42 cakes (<requirement_amount>/42)"
  },
  "progressActions": []
}
```

Use existing `PLANET_SKILL_POINTS` / `PLANET_SKILL_SUBTYPE_POINTS` with `dataType: COUNT` for ordinary logging, mining, mob kills, smelting, taming, farming, and fishing when their source is functional. Subtypes sum together: 500 sand **and** 50 husks need two entries. `qNN.partN` IDs keep proposal parts identifiable without introducing a composite requirement or changing the UI's independent entries.

The main array, `dailyChallenges`, and `weeklyChallenges` accept the four tracked families below. `PROGRESSION` supports the main array only; lifetime set membership must not be presented as fresh daily/weekly activity. Tracked requirements cannot be unlock costs. New families use explicit definitions; existing templates continue to work for existing types. Parameterized templates for the new families are not implemented.

## Families and schema

| Type | Options | Meaning |
| --- | --- | --- |
| `EVENT_COUNT` | `event`, `amount`, `aggregation`, optional `distinctBy`, `filters` | `COUNT`: one qualifying event; `SUM` (default): supplied quantity; `DISTINCT`: distinct scalar source-field values. |
| `INVENTORY` | `mode: ACHIEVEMENT`, `amount: 1`, either `items` or `exactAny`, optional `slots`, `filters` | All item quotas must hold in one player's snapshot at the same time. Completion latches. Material quantities sum across selected slots. |
| `DISTANCE` | `amount` in blocks, `continuous` (default false), `filters` | Cumulative planet travel, or the best uninterrupted individual-player run. Uses actual movement, never teleport distance. |
| `DURATION` | `amount` in seconds, `continuous` (default false), `filters` | Qualifying server ticks divided by 20. Continuous runs belong to one player; cumulative mode sums qualifying time across members. Lag can make elapsed wall time longer. |
| `PROGRESSION` | `source`, nonempty unique `ids` | Every referenced ID must be present. Sources: `UNLOCKED_REGIONS`, `REWARDED_REGIONS`, `COMPLETED_QUESTS`. Quest refs use `region:ONCE:entry-id`, including each part of a multipart quest. |

`INVENTORY.items` is a map such as `{"IRON_HELMET":1,"IRON_CHESTPLATE":1,"IRON_LEGGINGS":1,"IRON_BOOTS":1}`. Each material has its own positive integer minimum. `exactAny:42` means one material totals exactly 42, not a single stack of 42. Material metadata variants share the same material total.

Inventory slots:

- `CONTENTS` (default): storage, armor, and offhand; excludes cursor/ender chest.
- `STORAGE`: the 36 storage/hotbar slots.
- `ARMOR`: equipped armor slots only.
- `DOUBLE_CHEST`: contents of a real double chest when the member closes it. No chest scan runs every tick.

Inventory observations occur on Paper inventory-slot changes, with a once-per-second fallback for online eligible members. `CURRENT` is deliberately rejected: this implementation exposes achievements, not durable-looking stale live equipment snapshots on remote servers. General inventory item metadata predicates are not supported; crafting dye variants and event-time full-storage enchantment checks are supported explicitly below.

Example: 500 blocks without dismounting:

```json
{
  "id": "horse-ride-v1",
  "requirement": {
    "type": "DISTANCE",
    "amount": 500,
    "continuous": true,
    "filters": {"movement":"RIDING", "vehicle":"HORSE"},
    "metDescription": "<green>✔ Ride 500 blocks without dismounting",
    "notMetDescription": "<red>✘ Ride 500 blocks without dismounting (<requirement_amount>/500)"
  },
  "progressActions": []
}
```

## Source and filter catalog

All sources share these filters: `region` (existing region ID), `biome` (namespaced registry key), `environment` (Bukkit environment), `effect` (active namespaced potion-effect key), `x/y/z` (integer block coordinates), `block` (material at event/sample location), `fireResistance` and `freezing` (booleans). Player effects and freezing are sampled from the actor; location fields use the event location. An `effect` array means **any** listed effect, not all.

Each filter is an exact scalar, a nonempty array of alternatives, or an inclusive numeric `{"min":...,"max":...}` range. All filter fields must match. Unsupported names, unregistered sources, invalid materials/entities/registry values, incompatible options, duplicate IDs, impossible distinct quotas, unknown progression references, and progression cycles fail configuration loading. Requirements need both display descriptions. Keys and enum values are case-sensitive.

| Event source | Extra fields | Quantity / attribution |
| --- | --- | --- |
| `ITEM_CRAFT` | `material`, `dye`, `variant` | Actual output from Paper `ItemCraftedEvent`, including shift crafting. `dye` is a base `DyeColor`; `variant` is `MATERIAL/DYE` for exact base-color leather outputs. Mixed RGB colors are not base variants. |
| `ITEM_CONSUME` | `material` | One consumed item; use explicit food filters to exclude potions/milk. |
| `ITEM_ENCHANT` | `material` | One successful enchanting-table action. Not an anvil operation. |
| `ITEM_BREAK` | `material` | One item whose durability is exhausted. |
| `BLOCK_PLACE` | `material` | One successful placed block. |
| `BLOCK_BREAK` | `material`, `weapon`, `silkTouch` | One qualifying break, including the plugin's internal break path. Counts placed blocks too. Use ordinary skill counts when natural-block semantics are needed. Does not provide placed-then-broken provenance. |
| `ENTITY_BREED` | `entity`, `variant` | One newborn with an explicit player breeder. Unattributed villager breeding does not count. `variant` captures entity variants (e.g. `BROWN` for brown mooshrooms). |
| `ENTITY_SHEAR` | `entity`, `variant` | One successful player shear action. `variant` captures entity variants (e.g. `BROWN` for brown mooshrooms). |
| `ENTITY_KILL` | `entity`, `weapon`, `projectile`, `storageMaterial`, `storageEnchantment` | Final killed stack quantity from the existing death pipeline after stack modifiers. Weapon is the direct melee item, or `TRIDENT` for the player's thrown trident; unrelated last-held items do not qualify. Projectile records its entity type. |
| `PLAYER_DAMAGE` | `cause`, `health` | One noncancelled positive-damage event that leaves the player alive; `health` is predicted post-final-damage health, in health points (1 = half a heart). |
| `XP_GAIN` | — | Positive experience gains from Bukkit `PlayerExpChangeEvent` as well as direct server `giveExp` paths in entity death, block break, and fishing handlers. |
| `BUCKET_FILL` | `material` | One successful bucket fill, using the resulting item. |
| `VILLAGER_TRADE` | `material`, `entity` | One successful vanilla villager/wandering-trader purchase; material is the result. Not custom spawn merchants or player middlemen. |
| `TRADE_SPEND` | `material`, `entity` | Consumed ingredient quantity on the same trade, using adjusted first-ingredient price and the second ingredient. |
| `TNT_DETONATE` | — | One successful TNT explosion attributed by Bukkit to the player. Unattributed redstone chains are excluded. |
| `REGION_ENTER` | — | Existing `PlanetPlayerRegionEnterEvent`; destination supplies the region. |
| `FISH_CATCH` | `material`, `waterCatch`, `variant` | Catches from `PlayerFishingSuccessEvent` (`waterCatch: true`) and `FishingLootDropEvent` with specific caught item material and quantity. |
| `ITEM_SMITH` | `material`, `trim`, `trimMaterial` | Successful smithing table extraction via `SmithItemEvent`. `trim` is the namespaced pattern key (e.g. `minecraft:coast`); `trimMaterial` is the trim material key. Supports `DISTINCT` aggregation by `trim`. |
| `ENTITY_BUILD` | `entity` | Golem or boss construction (`BUILD_SNOWMAN`, `BUILD_IRONGOLEM`, `BUILD_WITHER`) attributed deterministically to the player placing the head block. |
| `POTION_BREW` | `material` | Potion brewing completion via `BrewEvent` attributed to the planet members for the brewed stand. |
| `BLOCK_FERTILIZE` | `material` | Bone meal fertilization via `BlockFertilizeEvent`. |
| `ENTITY_MOUNT_DEATH` | `entity`, `cause` | Mount death attributed to the active or recent rider when the mount (e.g. `PIG`) dies from a specified damage cause (e.g. `FALL`). |
| `BUCKET_ENTITY` | `entity`, `material`, `variant` | Capturing an entity into a bucket via `PlayerBucketEntityEvent`. `variant` captures tropical fish pattern/color combinations for distinct variant quotas. |

`storageMaterial` means all 36 storage slots are nonempty and hold that material. `storageEnchantment: "minecraft:sharpness@1"` requires that exact level on every storage item; other enchantments may also exist. These are event-time predicates, not a claim that the player maintained that equipment throughout a dungeon.

`DISTANCE` and `DURATION` additionally accept `vehicle` (entity type), `vehicleOwner` (rider is the tameable vehicle's owner), `surface` (material directly below sampled feet/vehicle), and `movement`: `RIDING`, `SWIMMING`, `WALKING` (on ground), or `AIRBORNE` (neither mounted, swimming, nor grounded). For distance, a zero-length movement never adds progress. These movement states do not establish an AFK loop or physical stillness.

## Scope, persistence, and migration

- New tracked progress begins **after that region unlocks** and observes future events. It never invents historical craft/movement records. Existing ONCE skill requirements retain lifetime totals. This is an explicit rollout assumption; see the coverage manifest for additional content interpretations.
- Actors must be online survival/adventure members in their own hosted planet world. Visitors, creative/spectator activity, other planets, lobby, and separate dimensions do not gain new tracked credit. Planet scope means members share normal counters; it does not imply unimplemented cross-dimension/lobby routing.
- Continuous runs reset on dismount, teleport, world change, death, logout, losing eligibility, and calendar rollover. Session state is per player and planet. A completed/best run is persisted; unfinished runs do not resume across restart/transfer. Movement jumps over 16 blocks in one event are discarded and reset the run.
- Counter values and distinct sets are capped once the goal is reached. Period state overwrites the previous UTC day/week, rather than growing an unbounded per-day key history. Daily/weekly goals use their own period values, not lifetime baselines. Existing skill baseline handling is retained.
- `PlanetData.questProgress` stores immutable state values in a concurrent map. `RemotePlanetData` receives detached map snapshots, with no live Bukkit objects. `isMet` and `getProgress` only read those snapshots.
- Mutations run on the primary thread. Remote notifications are batched once per second and flushed on quit and planet shutdown. Existing planet saves (30 seconds and shutdown lifecycle) persist the new fields. This is not a transaction journal: a process crash can lose unsaved progress, as with existing planet statistics. Remote display may lag by up to a second.
- New named ONCE entries latch their completion into existing `regionChallenges` as well. Old unnamed entries retain `region:period:index` keys. Existing rewarded regions keep their reward and do not award another unlock point. Legacy index keys are not reassigned to the new named goals; old counters cannot prove new quest history.
- Do not rename IDs or reuse an ID for a different goal without an explicit content/data migration. Parameterized new-family templates, live inventory conditions, timed windows, ordered sequences, general provenance, arbitrary item metadata, and dungeon-run invariants are not implemented and must not be approximated with independent totals.

## Integration boundary

Before region configuration loads, register a **source**, not a quest name, using `QuestSources.register("PLUGIN_ACTION", fieldValidators)`. Register only when the provider is actually installed and its adapter is enabled. Unknown source names fail at load time. Then emit authoritative successful actions on the primary thread:

```java
final var attributes = QuestTracker.attributes(player, eventLocation);
attributes.put("activity", activityId);
QuestTracker.emit(player, "PLUGIN_ACTION", quantity, attributes);
```

Validators receive each scalar/range bound and must reject invalid typed values. Use stable provider IDs in attributes and scalar fields for `DISTINCT`. Do not mutate an event into completion, guess the nearest actor, count cancelled attempts, or call this API off-thread. New sources must document quantity, attribution, duplicate-delivery, and timing semantics. The current boundary accepts only local owned-planet actions; external backends need a separately implemented owner-server routing/deduplication adapter before claiming support.

## Verification and rollout

The regression suite covers quantity versus event aggregation, distinct-set persistence/rollover/capping, independent continuous-run maxima, stable versus legacy keys, invalid config rejection, typed filters, requirement serialization, and bundled material/entity IDs. Existing tests remain enabled. A structural audit verifies all 138 proposal entries, separate parts, identical resource files in both repositories, and unchanged non-requirement region fields.

Live Paper startup/registry loading, Mongo persistence across a real restart, remote-server synchronization, and in-game event behavior still need staging verification. In particular check cancelled crafts and shift output, trident versus swapped weapon kills, stacked kill quantities, exact inventory totals and double chests, two members' interrupted horse rides, poison/snow/death resets, UTC rollover, reward idempotency, and GUI descriptions.

Deploy the PRSkyblock build to all relevant game servers before the matching PRInfra configuration. Mixed old/new versions are not supported for the new schema. Keep both PRs in draft until staging checks and the omitted-quest/content decisions are reviewed. No server deployment or merge is part of these changes.
