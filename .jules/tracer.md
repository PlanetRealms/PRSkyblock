## 2026-10-01 - Planet Upgrades Remote State Synchronization

**Learning:** When non-level planet upgrades (such as member limit, bank limit, generator cooldown, crop growth speed, spawner time/amount, and fishing time) are applied via `RemotePlanetPlayerUpgradeEvent`, `PlanetData.postRemoteChange()` must be explicitly called upon success. Without calling `planetData.postRemoteChange()`, `RemotePlanetDataUpdateEvent` is never published over RabbitMQ, causing `RemotePlanetManager` caches on non-hosting backend servers to hold stale upgrade levels while the hosting server holds the updated state.

**Action:** Whenever mutating `PlanetData` field objects directly (like `planetData.getUpgrades()`) inside remote listeners or RPC handlers, ensure `planetData.postRemoteChange()` is called so the update is broadcast to all `RemotePlanetManager` caches across the network.
