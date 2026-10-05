## 2026-10-01 - Planet Upgrades Remote State Synchronization

**Learning:** Planet upgrades must be initiated via `PlanetData.upgrade(upgrade)` rather than `planetData.getUpgrades().upgrade(upgrade)`. `PlanetData.upgrade(upgrade)` encapsulates the call to `this.upgrades.upgrade(upgrade)` and automatically triggers `this.postRemoteChange()` when the upgrade succeeds. This guarantees `RemotePlanetDataUpdateEvent` is published over RabbitMQ to keep `RemotePlanetManager` caches across all backend servers in sync.

**Action:** Never call `planetData.getUpgrades().upgrade(upgrade)` directly when applying a planet upgrade. Always call `planetData.upgrade(upgrade)` on `PlanetData` so `postRemoteChange()` is automatically invoked.
## 2026-03-31 - Remote RPC Listener Validation and Execution Safety

**Learning:** Remote RPC Event subscribers (such as `RemotePlanetPlayerInviteAcceptListener`, `RemotePlanetPlayerInviteRemoveListener`, `RemotePlanetPlayerInviteSentListener`, and `RemotePlanetBankSetBalanceListener`) receive RPC calls from remote backend servers to mutate local planet state. When processing RPC events, listeners must never assume that `planetDataManager.getFromCache(planetId)` is non-null because planets can be unloaded or transferred between backend servers. Additionally, when internal helper functions (like `handleInviteAccept` or `handleDeInvite`) return a `boolean` indicating operation success or failure, listeners must capture and return that boolean via `RPCResponse.forEvent(event, success)` rather than blindly returning `true`. Returning `true` on failure tricks the originating server into updating its cache with invalid state.

**Action:** In all Remote RPC Event listeners, validate local state/cache presence before proceeding, capture internal boolean operation results, and wrap execution in try-catch blocks that log errors and return `RPCResponse.forEvent(event, false)` on failure or missing state.
