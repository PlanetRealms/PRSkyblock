## 2026-10-01 - Planet Upgrades Remote State Synchronization

**Learning:** Planet upgrades must be initiated via `PlanetData.upgrade(upgrade)` rather than `planetData.getUpgrades().upgrade(upgrade)`. `PlanetData.upgrade(upgrade)` encapsulates the call to `this.upgrades.upgrade(upgrade)` and automatically triggers `this.postRemoteChange()` when the upgrade succeeds. This guarantees `RemotePlanetDataUpdateEvent` is published over RabbitMQ to keep `RemotePlanetManager` caches across all backend servers in sync.

**Action:** Never call `planetData.getUpgrades().upgrade(upgrade)` directly when applying a planet upgrade. Always call `planetData.upgrade(upgrade)` on `PlanetData` so `postRemoteChange()` is automatically invoked.
## 2026-03-31 - Remote RPC Listener Validation and Execution Safety

**Learning:** Remote RPC Event subscribers (such as `ForwardPlanetPlayerInviteAcceptListener`, `ForwardPlanetPlayerInviteRemoveListener`, `ForwardPlanetPlayerInviteSentListener`, and `ForwardPlanetBankSetBalanceListener`) receive RPC calls from remote backend servers to mutate local planet state. When processing RPC events, listeners must never assume that `planetDataManager.getFromCache(planetId)` is non-null because planets can be unloaded or transferred between backend servers. Additionally, when internal helper functions (like `handleInviteAccept` or `handleDeInvite`) return a `boolean` indicating operation success or failure, listeners must capture and return that boolean via `RPCResponse.forEvent(event, success)` rather than blindly returning `true`. Returning `true` on failure tricks the originating server into updating its cache with invalid state.

**Action:** In all Remote RPC Event listeners, validate local state/cache presence before proceeding, capture internal boolean operation results, and wrap execution in try-catch blocks that log errors and return `RPCResponse.forEvent(event, false)` on failure or missing state.
## 2026-10-06 - Remote Planet Bank Operations Require RPC Validation

**Learning:** Remote planet bank deposits and withdrawals (`ForwardPlanetPlayerBankDepositEvent` and `ForwardPlanetPlayerBankWithdrawEvent`) must be RPC events (`ForwardPlanetPlayerRPCEvent<Boolean>`) rather than fire-and-forget events (`RemotePlanetPlayerEvent`). If fire-and-forget is used, the originating server may deduct or deposit player funds without verifying if the receiving server hosting the planet actually applied the bank modification (e.g., if the planet was unloaded, missing from cache, or exception occurred). Callers must use `postToServerAndWaitForResponse` and check for `Boolean.TRUE` before finalizing player economy changes, providing automatic refunds or failing cleanly if the remote operation returned `false` or completed exceptionally.

**Action:** Always use RPC events (`ForwardPlanetPlayerRPCEvent<Boolean>`) for cross-server economy/bank operations across servers, and verify `Boolean.TRUE` responses prior to committing local state or economy mutations.

## 2026-10-12 - Remote Trade Event Listeners Require PlayerTrade Instance Validation

**Learning:** In cross-server trading, remote event listeners (`RemotePlayerTradeItemAddListener`, `RemotePlayerTradeItemRemoveListener`, `RemotePlayerTradeMoneyOfferListener`, and `RemotePlayerTradeSetAcceptListener`) receive events to mutate state for a specific player involved in a trade. Calling `trade.getPlayerInstance(playerId)` can return `null` if the player UUID in the event does not belong to the trade instance (e.g., due to invalid/malicious events, missing state, or cancelled trades). Listeners must explicitly validate `trade.getPlayerInstance(playerId)` for null before accessing fields or methods like `.getItems()`, `.setMoneyOffer()`, or `.setAccepted()`.

**Action:** Always check that `trade.getPlayerInstance(playerId)` is non-null before mutating trade instance state in Remote Trade event listeners, logging an error via `DEBUG_LOGGER.error` and returning early if null.

## 2026-10-18 - Target Server Event Routing vs Local Execution [CRITICAL]

**Learning:** **CRITICAL INVARIANT:** In `PREvents` (`PRToolkit`), publishing a remote event to the current instance (`INSTANCE.getServerId()`) will acknowledge the message in RabbitMQ but will **NOT** consume or deliver it to local `@PRRemoteListener` subscribers (due to `x-source-instance` self-filtering). Therefore, remote events must never be published to `INSTANCE.getServerId()`.

**Action:** When performing cross-server or local event-driven mutations, always check whether `targetServer` is the local instance:
- `if (targetServer != null && !targetServer.equals(INSTANCE.getServerId()))`: target is a **remote server** -> publish the remote event via `eventBus.postToServer(event, targetServer)`.
- `else`: target is the **current server** -> handle the state mutation locally on cached data instead.

## 2026-10-18 - Avoid Bukkit API Calls in Remote Event Subscriber Threads

**Learning:** Remote Event subscriber methods (`onEventInternal`) execute on RabbitMQ worker threads. Calling Bukkit API methods such as `Bukkit.getPlayer(uuid)` in these listeners introduces thread-safety hazards and potential `ConcurrentModificationException`s. Instead, look up cached plugin data objects directly via `PRPlayerManager.getFromCache(uuid)` or `PlanetDataManager.getFromCache(uuid)`.

**Action:** Do not invoke `Bukkit.getPlayer(uuid)` in Remote Event subscriber threads to gate access to cached player data; look up `PRPlayer` directly via `playerManager.getFromCache(uuid)` and handle `null` cache results cleanly.

## 2026-10-24 - Planet Point Purchase Operations Require RPC Validation and Refund Handling

**Learning:** Planet point purchases (`ForwardPlanetPlayerPurchasePointEvent`) involve player money deductions and cross-server planet state updates. When a player purchases planet points from a server other than the server hosting the planet, `ForwardPlanetPlayerPurchasePointEvent` must be a Remote RPC Event (`ForwardPlanetPlayerRPCEvent<Boolean>`). Callers must handle `PREconomyType.MONEY.withdraw` asynchronously, dispatch `postToServerAndWaitForResponse`, and verify `Boolean.TRUE` before notifying the player. If the remote server fails to process the point purchase (due to missing planet cache or exception) or if local execution fails, caller code must refund the player's money via `PREconomyType.MONEY.deposit`.

**Action:** Always use RPC events (`ForwardPlanetPlayerRPCEvent<Boolean>`) for cross-server point purchases and provide automatic player refunds on remote operation failure, exceptions, or missing local cache.
