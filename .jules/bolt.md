## 2025-05-18 - Avoid `Set.copyOf` on High-Frequency Hotspot Getters
**Learning:** Returning `Set.copyOf(concurrentSet)` in getter methods invoked inside 1-second scheduled tasks or frequent event listeners (e.g., `PlanetSpawnerTask`, `PlanetOreGeneratorTask`, `PlanetCropsGrowthTask`, `BlockBreakHandler`) causes continuous O(N) allocation churn and garbage collection pressure.
**Action:** Prefer `Collections.unmodifiableSet(set)` for `ConcurrentHashMap`-backed fields in runtime instances to provide thread-safe, read-only set views with O(1) getter complexity.

## 2026-10-01 - Cache Put Placement in High-Frequency Delta Tasks
**Learning:** When eliminating redundant `cache.put(...)` calls in high-frequency delta-checking tasks (e.g., 2-tick `PlayerHeldItemCheckTask`), `cache.put` must be placed inside the `if (itemChanged)` block *after* any early-continue retry checks (such as `prPlayer == null`). Placing `cache.put` before early-continue checks records the new state immediately while skipping handlers, causing subsequent ticks to evaluate `itemChanged` as false and permanently miss processing the state change.
**Action:** Always place state/cache updates at the end of the change processing block after all required entity validity checks pass.

## 2026-10-02 - Prefer `Bukkit.getOnlinePlayers()` over `playerManager.getValues()` in Periodic Tasks
**Learning:** Iterating `PRPlayerManager.getValues()` in high-frequency (tick or second-level) tasks scans every cached player in memory (including offline players). This causes unnecessary O(cached_players) stream processing, GC allocation churn, and redundant player lookups.
**Action:** In periodic tasks targeting active player state (e.g., `MomentumTask`, `PlayerPlaytimeTask`), iterate over `Bukkit.getOnlinePlayers()` directly and look up active instances via `playerManager.getFromCache(uuid)` to keep tick time complexity O(online_players).

## 2026-10-02 - Code Formatting & Style Preferences for Tasks
**Learning:** In task implementations: 1) Omit inline comments inside method bodies; 2) Omit curly brackets `{}` for single-line statements (`if`, `for`, `else`); 3) Prefer guard clauses (`if (condition) continue;`) over nested blocks.
**Action:** Always format single-line control statements without brackets and use guard clauses without redundant comments.

## 2026-10-03 - Do Not Add Inline Comments Explaining Optimization Code Changes
**Learning:** Adding explanatory comments inside method bodies for routine performance optimizations is discouraged in this codebase as it adds code clutter.
**Action:** Omit inline optimization comments in method implementations unless explaining complex/non-obvious algorithm features or domain rules.

## 2026-10-10 - In-Place Location Mutation Pitfall and Primitive Surface Search in Tick Tasks
**Learning:** `Location#add(...)` in Bukkit mutates the instance in-place. When computing predicted coordinates in tick tasks, calling `current.add(...)` mutates `current`, causing subsequent checks on `current` to inspect the predicted position instead of the actual entity location. Constructing a `new Location` with primitive coordinate sums avoids mutating `current` and eliminates `Location.clone()`, `Vector.clone()`, and `new Vector(...)` allocations. Additionally, using primitive block coordinates `(x + dx, y, z + dz)` with `World#getBlockAt(...)` in spatial search loops eliminates hundreds of short-lived `Location` allocations per tick.
**Action:** In high-frequency tick tasks, construct new locations using primitive coordinate arithmetic and perform spatial scans with integer block coordinates rather than cloning `Location` objects in loops.

## 2026-10-15 - Zero-Allocation Membership Checks in High-Frequency Border Tasks
**Learning:** Calling `PlanetData#getMembersUUIDs(true)` in high-frequency tick tasks (e.g., `PlanetBorderEffects#tick()`, every 5 ticks) constructs temporary `HashSet` and immutable `Set` copy objects for every tick. Providing a direct $O(1)$ allocation-free `isMember(UUID)` method on `PlanetData` eliminates intermediate collection allocations during tick loops.
**Action:** Always provide and use O(1) membership check methods on data containers when checking set membership in tick loops or event listeners rather than fetching snapshot collections.

## 2026-10-26 - Primitive Coordinate Distance & Early Guard in Spherical Block Loops
**Learning:** When generating 3D spherical structures (e.g., `Meteor.createMeteor`), calculating distance using `block.getLocation().distanceSquared(center)` creates temporary `Location` allocations for every coordinate in the bounding cube and calls `World#getBlockAt` before checking radius bounds. Hoisting coordinate offsets `dx^2 + dy^2` to outer loops and calculating primitive distance `dx2 + dy2 + dz*dz` in early guard clauses eliminates 100% of temporary `Location` object allocations and skips ~48% of `World#getBlockAt` calls.
**Action:** In spatial sphere generation loops, calculate primitive coordinate distance squared before accessing world block data or instantiating location objects.
