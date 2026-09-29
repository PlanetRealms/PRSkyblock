## 2025-05-18 - Avoid `Set.copyOf` on High-Frequency Hotspot Getters
**Learning:** Returning `Set.copyOf(concurrentSet)` in getter methods invoked inside 1-second scheduled tasks or frequent event listeners (e.g., `PlanetSpawnerTask`, `PlanetOreGeneratorTask`, `PlanetCropsGrowthTask`, `BlockBreakHandler`) causes continuous O(N) allocation churn and garbage collection pressure.
**Action:** Prefer `Collections.unmodifiableSet(set)` for `ConcurrentHashMap`-backed fields in runtime instances to provide thread-safe, read-only set views with O(1) getter complexity.
