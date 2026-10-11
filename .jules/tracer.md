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

## 2026-10-20 - Remote Planet and Member Setting State Synchronization

**Learning:** When a remote server broadcasts setting updates (`RemotePlanetPlayerChangedPlanetSettingEvent` or `RemotePlanetPlayerChangedMemberSettingEvent`), receiving servers must check that `planetDataManager.getFromCache(planetId)` and `planetData.getMembers().get(memberId)` are non-null. Additionally, `RemotePlanetPlayerChangedPlanetSettingListener` must mutate local setting state—calling `planetData.getSettings().setValueAndCallEvent(...)` if a local `PlanetInstance` exists or `setting.setValue(...)` if not—and refresh open `PlanetSettingsGUI` windows via `this.updateGuis(planetId)`.

**Action:** Ensure all remote setting event listeners mutate local cached/instance settings and refresh corresponding GUIs on receiving servers, while validating that cached `PlanetData` and `PlanetMember` instances are non-null.
