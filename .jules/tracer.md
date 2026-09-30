## 2025-05-18 - Planet Data Mutators Must Invoke postRemoteChange()

**Learning:** `PlanetData` state changes (such as planet upgrades in `RemotePlanetPlayerUpgradeListener`) mutate in-memory state on the hosting server. Unless `planetData.postRemoteChange()` is called after mutation, `RemotePlanetDataUpdateEvent` is not published over RabbitMQ, leaving `RemotePlanetManager` caches on other backend servers stale.

**Action:** Whenever handling Remote RPC or local mutation events that update `PlanetData` sub-objects (like `PlanetUpgrades`), always verify that `planetData.postRemoteChange()` is called on success to broadcast the updated state.
