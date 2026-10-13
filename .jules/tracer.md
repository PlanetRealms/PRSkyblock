## 2026-10-01 - Planet Upgrades Remote State Synchronization

**Learning:** Planet upgrades must be initiated via `PlanetData.upgrade(upgrade)` rather than `planetData.getUpgrades().upgrade(upgrade)`. `PlanetData.upgrade(upgrade)` encapsulates the call to `this.upgrades.upgrade(upgrade)` and automatically triggers `this.postRemoteChange()` when the upgrade succeeds. This guarantees `RemotePlanetDataUpdateEvent` is published over RabbitMQ to keep `RemotePlanetManager` caches across all backend servers in sync.

**Action:** Never call `planetData.getUpgrades().upgrade(upgrade)` directly when applying a planet upgrade. Always call `planetData.upgrade(upgrade)` on `PlanetData` so `postRemoteChange()` is automatically invoked.
## 2026-03-31 - Remote RPC Listener Validation and Execution Safety

**Learning:** Remote RPC Event subscribers (such as `RemotePlanetPlayerInviteAcceptListener`, `RemotePlanetPlayerInviteRemoveListener`, `RemotePlanetPlayerInviteSentListener`, and `RemotePlanetBankSetBalanceListener`) receive RPC calls from remote backend servers to mutate local planet state. When processing RPC events, listeners must never assume that `planetDataManager.getFromCache(planetId)` is non-null because planets can be unloaded or transferred between backend servers. Additionally, when internal helper functions (like `handleInviteAccept` or `handleDeInvite`) return a `boolean` indicating operation success or failure, listeners must capture and return that boolean via `RPCResponse.forEvent(event, success)` rather than blindly returning `true`. Returning `true` on failure tricks the originating server into updating its cache with invalid state.

**Action:** In all Remote RPC Event listeners, validate local state/cache presence before proceeding, capture internal boolean operation results, and wrap execution in try-catch blocks that log errors and return `RPCResponse.forEvent(event, false)` on failure or missing state.
## 2026-10-06 - Remote Planet Bank Operations Require RPC Validation

**Learning:** Remote planet bank deposits and withdrawals (`RemotePlanetPlayerBankDepositEvent` and `RemotePlanetPlayerBankWithdrawEvent`) must be RPC events (`RemotePlanetPlayerRPCEvent<Boolean>`) rather than fire-and-forget events (`RemotePlanetPlayerEvent`). If fire-and-forget is used, the originating server may deduct or deposit player funds without verifying if the receiving server hosting the planet actually applied the bank modification (e.g., if the planet was unloaded, missing from cache, or exception occurred). Callers must use `postToServerAndWaitForResponse` and check for `Boolean.TRUE` before finalizing player economy changes, providing automatic refunds or failing cleanly if the remote operation returned `false` or completed exceptionally.

**Action:** Always use RPC events (`RemotePlanetPlayerRPCEvent<Boolean>`) for cross-server economy/bank operations across servers, and verify `Boolean.TRUE` responses prior to committing local state or economy mutations.

## 2026-10-12 - Remote Trade Event Listeners Require PlayerTrade Instance Validation

**Learning:** In cross-server trading, remote event listeners (`RemotePlayerTradeItemAddListener`, `RemotePlayerTradeItemRemoveListener`, `RemotePlayerTradeMoneyOfferListener`, and `RemotePlayerTradeSetAcceptListener`) receive events to mutate state for a specific player involved in a trade. Calling `trade.getPlayerInstance(playerId)` can return `null` if the player UUID in the event does not belong to the trade instance (e.g., due to invalid/malicious events, missing state, or cancelled trades). Listeners must explicitly validate `trade.getPlayerInstance(playerId)` for null before accessing fields or methods like `.getItems()`, `.setMoneyOffer()`, or `.setAccepted()`.

**Action:** Always check that `trade.getPlayerInstance(playerId)` is non-null before mutating trade instance state in Remote Trade event listeners, logging an error via `DEBUG_LOGGER.error` and returning early if null.

## 2026-10-18 - Avoid Manual Local Event Execution Before Remote Event Bus Posting

**Learning:** When publishing a remote event using `eventBus.postToServer(event, targetServer)`, the remote event system dispatches the event to the target server's queue or message bus, where its corresponding remote listener (`@PRRemoteListener`) handles the mutation logic. If `targetServer` happens to be the local server (`INSTANCE.getServerId()`), calling the local mutation handler manually *before* calling `eventBus.postToServer(...)` causes the mutation (e.g. `handlePurchasePoints`) to be executed twice—once directly by the publisher and a second time when the local subscriber consumes the published event.

**Action:** Never invoke local state mutation methods directly before calling `eventBus.postToServer(event, targetServer)`. Allow `eventBus.postToServer` to route the event to the target server's registered `@PRRemoteListener` subscriber, which will safely process the event exactly once whether `targetServer` is local or remote.
