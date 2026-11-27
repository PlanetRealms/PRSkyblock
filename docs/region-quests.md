# Configurable Region Requirements

Region progression extends the existing `Requirement` architecture (`com.planetrealms.skyblock.requirement`) directly, avoiding any parallel quest engines or isolated trackers. Regions maintain an AND array of `PlanetRegionRequirement` entries evaluated via `RemotePlanetRequirementContext` against `RemotePlanetData` snapshots.

See [the complete proposal coverage](region-quest-coverage.md), its [machine-readable manifest](region-quest-coverage.json), and the [original proposal](region-quest-proposal.txt). Of the 138 proposed entries, 81 are `CONFIGURED` across the 20 default regions, while 57 remain explicitly documented as `BLOCKED` due to missing external plugins, custom bosses, or unspecified mechanics.

## Architecture & Requirement Structure

All activity-based region goals extend `RemotePlanetRequirement<V>` and plug directly into `RequirementAdapter` for serialization and deserialization:

- **Planet-Scoped Progression**: Qualifying actions performed by members in survival/adventure mode record strongly typed `PlanetActivityContext` instances in `PlanetData.getActivities()` (`PlanetActivityData`).
- **Detached Snapshots**: `PlanetData` remote sync posts updates to Redis/backend, creating read-only immutable snapshots in `RemotePlanetData` for thread-safe UI and progress evaluation across servers without blocking Bukkit threads.
- **Skill Stat Reuse**: Standard logging, mining, mob kills, smelting, taming, farming, and fishing continue to leverage `PLANET_SKILL_POINTS` and `PLANET_SKILL_SUBTYPE_POINTS` using existing skill statistic counters.

### Requirement Types

| Type | Class | Description |
| --- | --- | --- |
| `PLANET_SKILL_POINTS` | `RemotePlanetSkillPointsRequirement` | Standard skill points or subtype counts. |
| `PLANET_SKILL_SUBTYPE_POINTS` | `RemotePlanetSkillSubTypePointsRequirement` | Subtype-specific points or counts (e.g., specific logs, mobs). |
| `PLANET_CRAFT` | `RemotePlanetCraftRequirement` | Item crafting tracking; supports single material, material sets, and distinct counts. |
| `PLANET_BREED` | `RemotePlanetBreedRequirement` | Animal breeding by entity type. |
| `PLANET_SHEAR` | `RemotePlanetShearRequirement` | Entity shearing (e.g. brown mooshrooms). |
| `PLANET_INVENTORY` | `RemotePlanetInventoryRequirement` | Inventory milestone checks (e.g., 42 of any item, full armor sets). |
| `PLANET_DISTANCE` | `RemotePlanetDistanceRequirement` | Cumulative or continuous distance travel (horse, swimming, ice). |
| `PLANET_DURATION` | `RemotePlanetDurationRequirement` | Active time spent under specific status effects (poison, powder snow). |
| `PLANET_BLOCK_PLACE` | `RemotePlanetBlockPlaceRequirement` | Block placement quotas and coordinate milestones. |
| `PLANET_ENTITY_KILL` | `RemotePlanetEntityKillRequirement` | Kill tracking with specific weapons (trident, bare hands). |
| `PLANET_DAMAGE` | `RemotePlanetDamageRequirement` | Surviving damage events (e.g., fall damage down to half a heart). |
| `PLANET_TNT_DETONATE` | `RemotePlanetTntRequirement` | TNT detonations attributed to the player. |
| `PLANET_TRADE` | `RemotePlanetTradeRequirement` | Items/emeralds spent during trading. |
| `PLANET_ENCHANT` | `RemotePlanetEnchantRequirement` | Total items enchanted. |
| `PLANET_SMITH` | `RemotePlanetSmithRequirement` | Armor trim applications at smithing tables (including distinct trims). |
| `PLANET_ENTITY_BUILD` | `RemotePlanetEntityBuildRequirement` | Snow golem / iron golem construction. |
| `PLANET_BUCKET` | `RemotePlanetBucketRequirement` | Catching fish/entities into buckets (including distinct variants). |
| `PLANET_ITEM_CONSUME` | `RemotePlanetConsumeRequirement` | Food and stew consumption (including distinct food counts). |
| `PLANET_FERTILIZE` | `RemotePlanetFertilizeRequirement` | Bone meal fertilization in specific regions. |
| `PLANET_POTION_BREW` | `RemotePlanetPotionBrewRequirement` | Potions brewed in brewing stands. |
| `PLANET_MOUNT_DEATH` | `RemotePlanetMountDeathRequirement` | Mount deaths from specific damage causes (e.g. pig fall deaths). |
| `PLANET_FISH_CATCH` | `RemotePlanetFishCatchRequirement` | Water catches and specific caught loot items. |
| `PLANET_XP_GAIN` | `RemotePlanetXpGainRequirement` | Experience gained from all sources (events and direct `giveExp`). |
| `PLANET_BLOCK_BREAK` | `RemotePlanetBlockBreakRequirement` | Conditional block breaking (Silk Touch, Mining Fatigue, sword/shears). |
| `PLANET_ITEM_BREAK` | `RemotePlanetItemBreakRequirement` | Durability exhaustion across tool types. |

## Event Tracking

Events are handled centrally in:
- `PlayerPlanetActivityListener`: Listens to Bukkit events for crafting, breeding, shearing, placing, damaging, detonating, enchanting, smithing, building, bucketing, consuming, fertilizing, brewing, mount deaths, fishing, exp changes, and runs a periodic 1-second task for movement distance, effect durations, and inventory snapshot validations.
- `PlayerPlanetEntityKillListener`: Listens to `StackableMobKillEvent` and tracks weapon attributes and bare-hands kills.
- Direct XP integration hooks: `BlockBreakHandler`, `EntityDeathHandler`, and `FishCaughtHandler` record experience directly to `PlayerPlanetActivityListener.recordExp` whenever `giveExp` is called.

## Verification & Parity

Bundled resources in `PRSkyblock/src/main/resources/planet/worlds/default/regions` and deployed server files in `PRInfra/server-files/game-servers/common/plugins/PRSkyblock/planet/worlds/default/regions` are strictly byte-identical.
Documentation manifests in `PRSkyblock/docs` and `PRInfra/docs` remain in exact synchronization.
