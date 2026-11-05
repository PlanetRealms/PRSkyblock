# 2026-11-05 — Follow-up runtime fix: Gson constructor validates the receiver before hydration

- **Symptom:** Backend deserialization fails for `ServerPingNotification`: `Invalid communication origin for ServerPingNotification: LOBBY / lobby-1`. The class appears in the stack trace under `PRToolkit-0.3-SNAPSHOT-all.jar`.
- **Root cause:** Gson invokes the concrete message's no-arg constructor on the **receiving** backend. The superclass `PRCommunication()` populated fields with the *receiving* server's context and immediately called `validateOrigin()` **before** Gson could overwrite them with the proxy-origin fields in the JSON payload. Directional validation rejected the incomplete object.
- **Fix:** [PRProtocol PR #17](https://github.com/PlanetRealms/PRProtocol/pull/17) removes constructor-time validation and keeps it on the communicator send/receive boundaries. Adds Gson deserialization/origin validation JUnit regression tests.
- **Important rebuild chain:** publish fixed [PREvents #10](https://github.com/PlanetRealms/PREvents/pull/10) -> rebuild/publish `PRProtocol-all` with both fixes -> rebuild/publish **`PRToolkit-all:0.3-SNAPSHOT`** -> rebuild PRSkyblock against it and deploy new **PRToolkit** jar + PRSkyblock jar. Also rebuild/redeploy PRProxy using the updated `PRProtocol-all`. Merely rebuilding PRSkyblock cannot replace shaded `PRCommunication` in the PRToolkit jar.
- Live RabbitMQ verification and PRProtocol Java 25 tests/build still need to run on the fully published dependency chain.

---

# 2026-11-05 — Runtime blocker: PREvents AMQP header decoding

> **Confirmed transport bug in PREvents, not an exchange-name mismatch in PRInfra.**

- RabbitMQ returns AMQP string field-table headers as `com.rabbitmq.client.LongString` on receive. PREvents `RabbitMessageBus.acceptMessage()` previously required `x-message-type instanceof String`, rejected/NACKed genuine delivered requests/notifications and caused `ServerStartupManager` proxy RPCs to time out.
- Fix + String/LongString regression tests: [PREvents PR #10](https://github.com/PlanetRealms/PREvents/pull/10). Its GitHub Actions tests pass.
- PRInfra templates match: proxy and backend both point to `{{ network.name }}.proxy.events`; routing keys also match `PRProtocol.PROXY_SERVER_ID`. No PRInfra template changes necessary for this issue.
- **Deployment order:** merge PREvents #10, republish its `0.1-SNAPSHOT`, rebuild/republish `PRProtocol-all:0.1-SNAPSHOT`, then rebuild PRProxy and PRSkyblock and deploy **both**. Check updated PREvents code is actually bundled in the plugin jars; existing shaded artifacts will not change automatically.
- Still requires real RabbitMQ startup/integration tests. Startup timeout could also have other causes if the old transport is not in use; this code defect is independently real.

---

# 2026-11-05 — COMPLETED NAME/ROUTING MIGRATION; BUILD BLOCKED BY DEPENDENCIES (LATEST)

> **PR #304 remains DRAFT. NOT JAVA-COMPILED or RabbitMQ integration-tested. Do not merge/deploy.**
> This section supersedes old migration progress and stale branch-head references below.
> **Branch:** `feature/proxy-owned-auctions`, stacked on PR #273. **Source head before this handover update:** `e17449416d2894aaca52eef0132adb3cc67257f5`.

## Request versus notification design (intentional breaking change)

- Backend-to-backend *directed commands* use `ForwardRequest<R>` via `BackendCommunicator.forward(targetServer, request)`. Each such operation has a typed reply; failures must be observed (transport exception and negative/false result). Examples: trade invites, planet/visitor actions, bank/points/upgrade changes, teleport setup.
- Backend-to-backend *fanout state announcements* remain `RemoteEvent` notifications via `broadcast(...)` because there are multiple recipients and no single authoritative responder. Examples: player/planet cache updates, server started/stopped, chat broadcast, TPA state replication, advertisement bids, and season announcements. A targeted, explicitly reliable cache update is instead an RPC.
- Proxy-bound requests and notifications stay under the PRProtocol `ProxyBoundRequest` / `ProxyBoundEvent` hierarchy; do not repurpose backend Forward requests to talk to the proxy.
- The old `Remote*Event` and `Forward*Event` backend message classes have been renamed to `*Notification` / `*Request` under `remote.communication`. This is **not backwards compatible** with older deployments.
- Removed redundant `PlanetRPCRequest`, `PlanetPlayerRPCRequest`, `PlayerRPCRequest` base classes; their subclasses now use `PlanetRequest`, `PlanetPlayerRequest`, `PlayerRequest`. Renamed redundant trade class names to `TradeInviteSendRequest` and `TradeInviteAcceptRequest`. No remaining code should depend on the old classes.

## Directed communication and correctness fixes in this continuation

- `ServerStateSnapshotRequest`, `PlanetInviteModificationRequest` and `PlayerPrivateMessageAcknowledgeRequest` are **actual** typed Boolean RPCs, not notifications renamed to requests. Senders use `forward` and log negative responses and exceptions. Request handlers are annotated `@PRRequestListener`.
- Removed obsolete `getCommunicator().post(...)` from planet purge; uses `broadcast(...)`.
- Added `ForwardRequestMonitor.forward(...)` for fire-and-forget Boolean RPCs. Monitors explicitly returned false/null **and** transport exceptions, without swallowing the original future. Applied to planet leave, visitor ban/kick/kick-all/unban, member kick, tag changes, points awards, AI filter actions, planet invitations/acceptance, tag forwarding, and remote setting modifications.
- Remote planet/member setting change broadcasts are now gated on successful authoritative `forward` acknowledgements (rather than immediately broadcasting even after failure). Notification receivers perform player messaging/GUI actions on the Bukkit main thread.
- Planet point purchases now check integer/price overflow, wait for the withdrawal result and authoritative point-operation result before reporting success, enforce remaining daily allowance on the destination, and attempt to refund rejected/failed purchases. Economy mutation for refunds is dispatched on the Bukkit thread. **Limit:** a timeout after an applied operation is inherently ambiguous and a compensating refund can create an inconsistency without persistent transaction-id idempotency; do NOT treat this as money-safe until tested and journaled.
- Removed the one-time rename codemod and temporary callsite-scanning workflow after they ran; retained the continuous source audit and the manually runnable Java 25 compile workflow.

## Checks and evidence

- [Typed backend communication source audit](https://github.com/PlanetRealms/PRSkyblock/actions/workflows/communication-audit.yml) passed on 2026-11-05: **944 Java files**, 2,968 internal imports checked, **41 typed request handlers**, **36 notification handlers**, **0 directed send() calls**, **0 unresolved internal imports**.
- The same workflow used Java 25's compiler **parse phase** with no external artifacts: **944 Java files, 0 syntax errors**. This verifies parseable Java syntax, NOT types, dependencies, Lombok or API compatibility.
- [Java 25 Gradle compile workflow](https://github.com/PlanetRealms/PRSkyblock/actions/workflows/communication-compile.yml) reached Gradle, but `compileClasspath` resolution FAILED before compiling any project source: `com.planetrealms:PRToolkit-all:0.3-SNAPSHOT` unavailable to runner and `net.milkbowl.vault:VaultUnlockedAPI:2.20` returned JitPack HTTP 401. The workflow is now manually runnable / build-file triggered only to avoid repeatedly reporting the identical unresolved-dependency failure on every Java edit.
- No actual successful Java 25 compilation or two-backend RabbitMQ integration test has occurred.

## Still REQUIRED before merging

1. Supply/publish exact matching PREvents, PRProtocol, PRToolkit and other private dependency artifacts to the build environment; resolve VaultUnlockedAPI access; then run `./gradlew clean compileJava test` under Java 25 and fix all real compiler errors.
2. Run PRProxy plus 2+ PRSkyblock backends against RabbitMQ and verify handler reflection registration, startup/shutdown/discovery, redirected joins, cross-server chat/TPA, planet data, bank/points, trade escrow/settlement and auction claims.
3. Introduce durable idempotency and recovery for money/item-affecting requests (purchase, bank, auction and trading). Distinguish a transport timeout from a confirmed application failure; blindly retrying or refunding can duplicate value.
4. Resolve proxy-owned startup snapshot versus concurrent notification ordering: `replaceSnapshot` can erase newer notifications when the startup RPC finishes after them.
5. Review GUI optimism on remote setting failures (clicker sees immediate feedback before the authoritative RPC completes) and money mutations initiated while players are connecting/disconnecting; add tests.
6. Continue honoring the code-style preference: multiline method/logger calls put each argument on a separate line unless the entire call is short. Keep PR draft.

---

# CONTINUATION AUDIT AND MAIN-THREAD FIXES — 2026-11-04 (latest)

> **Status: PR #304 remains DRAFT and NOT COMPILE-/INTEGRATION-VERIFIED.** This section supersedes older statuses below. Do not merge or deploy yet.
>
> **Working branch:** `feature/proxy-owned-auctions`, stacked on PR #273. **Code head before this documentation update:** `6697b56b524d9417efea3593039f0f5ed65b8ef6`.

## Changes committed during handover continuation

1. `e125256` — fixed Bukkit thread access in proxy player unload, planet load, player disconnect, and player switch-server handlers. Unload now captures Bukkit state and fires the quit event on the main thread, persists the detached player off-thread, and acknowledges the RPC only once saving completes; a failed save completes the request exceptionally.
2. `e090767` — dispatched remote chat, private-message/spy notifications and reply acknowledgements on the main thread (these helpers access Bukkit players or fire Bukkit events).
3. `0dc84e1` — dispatched remote TPA request/accept/denial notifications on the main thread. Changed `PlayerTPRequestManager`'s two-tick expiration task from `Tasks.timerAsync` to `Tasks.timer`; that task accesses Bukkit players, plays sounds and mutates the same mutable request lists as the handlers.
4. `feea201` — forwarded player currency changes and planet upgrades now return their RPC result after main-thread execution instead of mutating player/world data in a RabbitMQ callback.
5. `6aa4fc3` — forwarded player-variable modifications and planet bank balance/deposit mutations are dispatched on the main thread before the Boolean RPC completes.
6. `9d7e771` — forwarded planet bank withdrawal, planet-tag mutation, and season state changes are dispatched on the main thread.
7. `63bfcc0` — forwarded player/planet booster mutation now occurs on the main thread, while planet persistence runs asynchronously and its result completes the RPC. Local online-player booster changes in `BoosterManager` were routed through the same main-thread utility.
8. `6697b56` — restored **immediate** local handling for TPA accept/deny when the calling command already runs on the Bukkit main thread; remote delivery still schedules safely, avoiding an extra-tick local regression.

## Source-level checks performed

- Inspected the current `BackendCommunicator`, `PRCommunicationReflection`, `ForwardRequest`, `Request`, `ServerStartupRequest` and `PlanetLoadResult` from merged PRProtocol `main`.
- Inspected all **77** `*Handler.java` files under PRSkyblock's `remote/` and `downstream/` trees. Their annotated communication types match the directly declared `RequestHandler` / `NotificationHandler` contracts in this source audit; no explicitly parameterized handler constructors were found. This does **not** replace compilation or runtime reflection validation.
- Checked indirect Bukkit access inside `PlayerChatManager`, `PlayerTPRequestManager`, planet and player lifecycle and forwarded booster/upgrade paths.
- Inspected PRToolkit `Tasks.timer` versus `timerAsync` implementation to confirm the former uses `async(false)`.
- No Java 25 Gradle build or RabbitMQ integration test was possible in this environment (only Java 21 installed, and no private Maven network access). PRSkyblock has no checked-in GitHub Actions workflow for compilation. **Do not claim that this branch compiles.**

## Remaining blockers and risks

1. **Build:** publish compatible snapshots in order (PRCommons if needed → PREvents → PRProtocol → PRToolkit #42 → PRSkyblock #304), run `./gradlew clean compileJava test` on Java 25, fix all compiler errors. This has not run.
2. **Runtime:** verify reflection registration, RabbitMQ request/notification routing, backend discovery, error/timeouts, player join/switch/unload, planet loading, cross-server chat/TPA and forwarding with one proxy and at least two backend instances.
3. **Startup race:** proxy-owned auction/history/booster `replaceSnapshot` can overwrite notifications received while the startup RPC is still in flight. Needs a deliberate synchronization/versioning design and test; no unverified fix was attempted here.
4. **Money/item durability:** auction claims, purchases and trade settlement can still be ambiguous on crashes/retries without durable idempotent journal/ack/replay. The communication refactor does not solve it.
5. **Further behavioral audit:** inspect forwarded invite/membership/purge and cached-state paths not covered by these fixes; verify database writes are not performed on the Bukkit thread, and check all remaining indirect Bukkit-sensitive helper calls.
6. **Regression validation:** especially confirm TPA accept/deny, chat logging/spy, booster add/remove and forwarded bank/upgrade outcomes, including failure and duplicate delivery. Java 25 static compilation and real integration are mandatory.

**Style reminder:** When writing multiline logger/method invocations, place each argument on its own line unless the entire call is genuinely short. Keep this existing PR as a draft until all the above pass.

---

# SOURCE AUDIT & CORRECTIONS — 2026-11-04 (latest)

**Current PRSkyblock branch head before this handover update:** `a07ad285afccf1c4d9559d0f03ad7fe6ad675bb4`.
The migration work now includes:

- Checked 160 message/handler/bootstrap Java files against the PRSkyblock + PRProtocol class trees and checked another 93 changed Java files outside the communication folders for stale imports and old methods. This is a **source-level audit, NOT a Java 25 compile**.
- Fixed `PlanetTagForwarder`'s leftover `getRemoteEventBus().postToServerAndWaitForResponse`; corrected stale static handler imports in `PlanetRegionUnlockGUI` and `PlanetUpgradeGUI`.
- Fixed private-message acknowledgements to avoid `BackendCommunicator.send` targeting the current backend instance; dispatches locally instead.
- Restored **advertisement bid replication**: `RemotePlanetAdvertisementBidEvent` is a backend notification, and the local GUI broadcasts once after applying its local bid. The transport discards self-origin messages. Old forwarded *requests* are unsuitable for fan-out. This supersedes the prior note that the fan-out should stay removed.
- `RemoteServerStartHandler` now captures Bukkit player/planet snapshot on the main thread and publishes it asynchronously.
- Added `ForwardRequestExecution.onMainThread` to share main-thread dispatch with proper RPC completion for formerly one-way forwarded actions. Several handlers now return `false` when target state is missing, and the player chat / planet setting / region-related handlers wait until main-thread work has finished.
- Reformatted multi-argument logger calls in migrated core services; continue respecting one-argument-per-line whenever a method call is multiline.
- Created **[PRToolkit #42](https://github.com/PlanetRealms/PRToolkit/pull/42)** (draft), removing five legacy `message_queue` classes incompatible with merged PREvents #9. PRProxy `main` already uses typed `ProxyCommunicator`.

**Still blocking readiness:**
1. The full Gradle build has **not** run: the available environment has Java 21 instead of the required Java 25 and has no network to resolve the private Maven SNAPSHOT dependencies. Compile and test PRCommons → PREvents → PRProtocol → PRToolkit #42 → PRSkyblock #304 against the same Maven local snapshot set.
2. RabbitMQ multi-backend integration verification, especially startup discovery, player loading/unloading, auction listing/claim, trade settlement, private messages, planet invitations, cross-server region unlock, bid synchronization, and listener error reporting.
3. Existing auction/trade monetary durability, idempotency, and rollback issues still require end-to-end tests; no guarantees about deployment safety without these.
4. Formerly one-way forwarding that schedules work **inside** its own business method may still only acknowledge admission to that work, not persisted completion. Audit actions with internal asynchronous persistence.
5. Log/format style should continue to be applied consistently when modifying remaining lines.

**DO NOT MERGE/DEPLOY** the cross-repository refactor until the above checks pass. PREvents #9 has merged, so PRToolkit #42 (or equivalent removal) is necessary before a fresh PRToolkit publication. PRProtocol was not modified by GitHub writes in this stage.

---

# CURRENT STATUS UPDATE — 2026-11-04, after all-part migration pass

**Working PR**: #304, branch `feature/proxy-owned-auctions`, stacked on PR #273. **This work is not yet build-validated or deployable.**
The full retrospective plan remains below; its old “NOT STARTED” labels are historical and MUST NOT be read as current progress. This section supersedes them.

**Committed progress after Part 1:**
- Proxy-facing handlers migrated: server startup/refresh/ping/shutdown, player load/unload/disconnect/switch, planet load, auction/cache, booster/cache, trade state/prepare/cancel/success, AI usage; typed PRProtocol messages, `@PRRequestListener` / `@PRNotificationListener`.
- Proxy-bound publishers migrated: `ServerStartupManager`, `AuctionHouseCache`, `BoosterManager`, `TradeManager`, `TradeRequestManager`, `PRPlayerManager`, `RemotePlayerManager`, `PlanetManager`, `RemotePlanetEventConvertor`, player admin purge and commands.
- Backend message roots migrated from PRToolkit to PRProtocol `RemoteEvent` + `ForwardRequest<R>`, including 13 formerly one-way forward commands now typed Boolean RPC requests.
- Backend notification handlers (~24) and forwarding request handlers (~34) converted to direct typed handler classes with reflection annotations. Old duplicate `Listener` classes were replaced.
- Most backend publishers migrated to `BackendCommunicator`, covering planet/player sync, chat, teleport, invites, region/upgrade, settings, banking, points, advertising, seasons and economy. Local dispatch now invokes specific typed handler classes rather than a deleted local RabbitEventBus.
- Backend server-start/stop discovery notifications restored, sent after handler registration; broker startup still registers handlers before consuming.
- Five unused legacy `*EventSubscriber` helper interfaces deleted in this pass; changed stale static method imports to new handler class names.

**Notable commits since Part 1** (chronological):
`66f252d`, `70cd57c`, `977f0ce`, `aed0bbb`, `5c93376`, `c959653`, `b29b95a`, `b1912a3`, `92b1a9b`, `7bcf7bf`, `75f673f`, `2fd796a`, `4775692`, `8274285`, `931c623`, `2e79199`, `94aae67`, `8974d7a`.

**Unfinished verification (BLOCKERS)**:
- End-to-end **Gradle Java 25 compilation has not been executed** in this environment. Need Java 25 and published local SNAPSHOT dependencies PREvents, PRProtocol, PRToolkit; then fix actual compiler errors.
- Audit for any old event/bus calls beyond the known files, stale references to renamed handler classes, raw Forward subclasses and absent imports. Do NOT merge until source audit is clean.
- Validate serialization/deserialization and routing in multi-server RabbitMQ; especially localhost events, message origins, startup/shutdown snapshot synchronization and moving Bukkit world/inventory operations to the correct thread. PREvents/PRProtocol have no old wire compatibility.
- The 13 old one-way `Forward*` actions return `completedFuture(true)` after invoking their legacy body; where body schedules work, the response only acknowledges dispatch, NOT successful completion. Replace with actual action results and check the caller's expectations.
- Auction purchase/claim and trade settlement already have known **durability/idempotency** gaps from PR #304; do not deploy valuable trading until addressed independently.
- Bidding uses a typed broadcast notification to replicate the increment to other backends; validate consistency across backend restarts and concurrent bids.
- User code style: multiline method calls must place each argument on its own line (especially `DEBUG_LOGGER.error`); short one-line calls may remain. Apply consistently to changed code before completion.
- Check that no PRToolkit `message_queue` types remain in PRSkyblock; PRToolkit itself is intentionally unchanged.

**Next actions:** full branch-specific audit → fix any remaining compilation/style/semantics issues → update this file and PR description → run complete Java 25 Gradle build and integration tests. Keep this PR draft until those succeed.

---

# PRSkyblock communication migration — durable handover

> **Status 2026-11-04: PART 1 BOOTSTRAP STAGED, NOT BUILDABLE/DEPLOYABLE.**
> This file and the linked PR description are the source of truth for continuing the migration. Update this file after every subsequent part, keeping completed work and remaining blockers accurate.

## GitHub state and dependency graph

- Project: `PlanetRealms/PRSkyblock`.
- **Working PR: #304**, head `feature/proxy-owned-auctions`, based on `refactor/standardize-remote-event-naming`.
- **Parent PR: #273**, head `refactor/standardize-remote-event-naming`, based on `main`. Do not rewrite or merge it without accounting for the stacked PR.
- PREvents refactor was merged to `main`: `RabbitMessageBus`, `RabbitMessage`, `RPCRequest<R>`, typed `RPCRequestHandler<Q,R>` (no `RPCResponse` wrapper).
- PRProtocol refactor was merged to `main`: sealed `PRCommunication` hierarchy, `BackendCommunicator` and `ProxyCommunicator`, `PRCommunicationReflection`, `@PRNotificationListener`, `@PRRequestListener`, `NotificationHandler<E>`, `RequestHandler<Q,R>`. `PRAnnotationsReflection.registerListeners(...)` now handles **only local** Bukkit/Velocity listeners.
- PRProxy refactor was merged to `main`: proxy is the authoritative auction/booster/trade owner and uses protocol `*Notification` and `*Request` messages with the new PREvents wire format.
- PRToolkit `main` **still contains** `com.planetrealms.toolkit.message_queue` (RemoteEvent/RemoteEventBus/RemoteRPCEvent and subscribers) at time of audit. Leave PRToolkit untouched during this PR; remove those files only after PRSkyblock and any other callers stop referring to them. User expects no more messaging in Toolkit.
- PRSkyblock currently declares `compileOnly("com.planetrealms:PRToolkit-all:0.3-SNAPSHOT")` in Gradle. Its transitive protocol/dependency artifact versions must be republished locally after merging PREvents/PRProtocol/PRToolkit.

## Intended end state (no backwards compatibility)

All PRSkyblock cross-server traffic uses **one** `BackendCommunicator` exposed as `PRSkyblock.INSTANCE.getCommunicator()`:

| Direction/type | New API | New message superclass | Receiver |
| --- | --- | --- | --- |
| backend -> proxy one-way | `notifyProxy(notification)` | `ProxyBoundEvent` | PRProxy `@PRNotificationListener` |
| backend -> proxy RPC | `requestProxy(request)` | `ProxyBoundRequest<R>` | PRProxy `@PRRequestListener` |
| proxy -> backend notification | `onFromProxy(...)` / reflection | `BackendBoundEvent` | PRSkyblock `@PRNotificationListener` |
| proxy -> backend RPC | `handleFromProxy(...)` / reflection | `BackendBoundRequest<R>` | PRSkyblock `@PRRequestListener` |
| backend -> backend one-way | `broadcast`, `send`, `sendToGroup` | `RemoteEvent` | PRSkyblock `@PRNotificationListener` |
| backend -> backend RPC | `forward(backendId, request)` | `ForwardRequest<R>` | PRSkyblock `@PRRequestListener` |

`RemoteEvent` is **notification only**, `ForwardRequest<R>` is **RPC only**; do not recreate the old untyped one-way Forward command hierarchy. Use direct response DTOs or Boolean/UUID/etc. Do not use an event/notification as an RPC result. Do not reintroduce `RPCResponse.forEvent`, `ProtocolEventBus`, `RabbitEventBus` or `PRRemoteListener`.

The protocol classes are located under `com.planetrealms.protocol.communication`, including domain subpackages `auction`, `booster`, `planet`, `player`, `player.connection`, `server`, `trade`, `ai`.

## Part 1 — Bootstrap (IN PROGRESS, code committed in this PR)

Changed `PRSkyblock.java`:
1. Removed the legacy `RemoteEventBus`/`ProtocolEventBus` and local RabbitEvent registry fields from the plugin bootstrap.
2. Added `BackendCommunicator communicator` (`@Getter` produces `getCommunicator()`) and queue-name fields.
3. Constructs the new communicator after initializing RabbitMQ and before declaring queues, using **two RabbitMQ channels** and the same existing configured exchanges.
4. Preserved existing routing names: `<serverId>.skyblock.events` bound to `rabbitmq.events-exchange` and `<serverId>.proxy.events` bound to `rabbitmq.proxy-events-exchange`; bindings include `RabbitMessageBus.BROADCAST_KEY`, `serverId` and `serverType.name().toLowerCase(Locale.ROOT)`. Both remain ephemeral queues with 10,000 ms expiry.
5. Defers `startListening(backendQueue, proxyQueue)` until after managers are initialized, local listeners have registered using `PRAnnotationsReflection.registerListeners`, app data is loaded, and `PRCommunicationReflection.registerBackend(classLoader, package, communicator)` has scanned the typed handlers.
6. Converts the proxy shutdown notification to `notifyProxy(new ServerShutdownNotification(players))`, guarded during incomplete enable.
7. Removes obsolete `PRProtocolPlatform.registerRemoteListener(...)` override (that method no longer exists).
8. **Explicit TODOs** remain for the old backend-to-backend start/stop broadcasts. Do not deploy this incomplete stack: missing events/handlers would be silently missed.

**Important:** Part 1 removes the old bus accessors, but many other PRSkyblock classes still call `getRemoteEventBus()`/`getProxyEventBus()`. The branch deliberately will not compile until the remaining parts replace those callers; this PR is an incremental migration stack, **not** a independently deployable release. Do not merge this PR early.

## Next parts — execute in this order

### Part 2: Proxy ↔ backend server/player/planet communication (NOT STARTED)

Migrate all existing `com.planetrealms.protocol.event.*` imports to the exact merged PRProtocol classes:

- `ServerStartupManager.informServerStartup()`: `getCommunicator().requestProxy(new ServerStartupRequest(ProtocolServerData.build()))` returning **`ServerStartupData`**, not an RPCResponse. Preserve retry handling, ensure snapshot application and startup sequencing on the backend (see Part 3).
- Server shutdown uses `ServerShutdownNotification` (done at bootstrap). Ping: handle `ServerPingNotification` and `notifyProxy(new ServerPingResponseNotification())`.
- Handle `ServerInfoRefreshNotification`; proxy now broadcasts it when coming online.
- Player load/unload: `PlayerLoadRequest`, `PlayerUnloadRequest`, returning `PlayerUnloadResult`; `PlayerDisconnectNotification`, `PlayerSwitchServerNotification`. Verify async data loading, sync Paper interactions, player UUID, planet transfer, and `PlayerUnloadResult.lastPlanetId()`.
- Planet load request: `PlanetLoadRequest` -> `PlanetLoadResult`, not `PlanetLoadedNotification`. Outbound planet notifications: `PlanetCreatedNotification`, `PlanetLoadedNotification`, `PlanetUpdatedNotification`, `PlanetShutdownNotification`.
- Player proxy actions: `PlayerRedirectRequest`, `PlayerDirectConnectNotification`, `PlayerBroadcastNotification`, `PlayerSendMessageNotification`, `PlayerPlaySoundNotification`, `PlayerPurgeNotification`, `PlayerPlanetIdChangedNotification`.
- AI usage: `AiChatUsageRequest`, with direct `ProtocolAiChatUsageData` result.
- Remove `SkyblockRPCRequestSubscriber` for migrated proxy-bound request handlers; new classes implement `RequestHandler<Q,R>` and have `@PRRequestListener(Message.class)`. Notifications implement `NotificationHandler<E>` and have `@PRNotificationListener(Message.class)`.
- For each outgoing call, choose targeted/broadcast/RPC semantics explicitly; don't mechanically translate all `post` to broadcast.

**Test:** proxy startup triggers server-info refresh and correctly rehydrates proxy state; backend startup RPC returns snapshots; player join/leave, reconnect, planet switch, ping and shutdown.

### Part 3: Proxy-owned auction/booster/trade migration (NOT STARTED)

Preserve business logic already developed in PR #304; focus on message APIs:

- Auction: `AuctionListingCreateRequest`, `AuctionListingRemoveRequest`, `AuctionListingPurchaseRequest`, `AuctionExpiredItemsClaimRequest`; incoming `AuctionListingUpsertNotification`, `AuctionListingRemoveNotification`, `AuctionHistoryUpsertNotification`, `AuctionHistoryRemoveNotification`.
- Boosters: `GlobalBoosterAddRequest`, `GlobalBoosterRemoveRequest`; `GlobalBoosterUpsertNotification` and `GlobalBoosterRemoveNotification`.
- Trades: `PlayerTradeStartRequest`, `PlayerTradeMutationRequest`, `PlayerTradeCancelRequest`; incoming `PlayerTradeStateNotification`, `PlayerTradeCountdownNotification`, `PlayerTradeCancelledNotification`, `PlayerTradeSuccessNotification`, and `PlayerTradePrepareRequest` (RPC verification).
- Startup snapshots: PRProxy returns auction/history/booster data as `ServerStartupData`; ensure ordering/race handling when notifications arrive before/while snapshots load. Keep existing proxy authority; backend caches are not independent Mongo owners.
- Do not inadvertently lose rollback/refund/escrow logic from PR #304.

**Pre-existing risk (separate from messaging):** trade commit is not durable/idempotent end-to-end; proxy may send one-way success and crash before both sides settle. Auction item/currency delivery and expired claims have analogous ambiguities under crashes. This migration must not falsely claim to solve those. Do not deploy valuable trading until durable journal/ack/replay is implemented and verified.

### Part 4: Backend ↔ backend notifications (NOT STARTED)

- Inventory all `Remote*Event` classes in PRSkyblock's `remote/event` packages, plus listeners in `remote/listener` and other package trees.
- Convert notification-only events to concrete `RemoteEvent` subclasses with clear `*Notification` names (no unnecessary `Remote` prefix) and preserve exact payload fields/serialization semantics.
- Replace `remoteEventBus.post(...)` with `getCommunicator().broadcast(...)` or targeted `send(id,...)` / `sendToGroup(group,...)` where appropriate.
- New typed `@PRNotificationListener` + `NotificationHandler<E>` replaces `@PRRemoteListener` / `RemoteEventSubscriber`.
- Restore backend-to-backend server startup/shutdown announcements (currently **removed from PRSkyblock bootstrap with TODO**), plus cache synchronization for planet/player/server/member/settings, chat, etc.
- Respect backend server identity and message origin validation. Do not reuse proxy-bound event classes for backend-only notifications.
- Inspect listeners for Bukkit main-thread requirements: RabbitMQ callbacks must schedule world/inventory operations on the Paper thread or the appropriate entity scheduler. Existing remote EventBus may previously have handled scheduling in PRToolkit.

### Part 5: Backend ↔ backend forwarded RPCs (NOT STARTED)

- Convert `Forward*Event` / `RemoteRPCEvent` and RPC-like `Remote*Event` to `ForwardRequest<R>`.
- Producers use `getCommunicator().forward(targetServerId, request)`, direct typed `CompletableFuture<R>`.
- Consumers use `@PRRequestListener` and `RequestHandler<Q,R>`, returning `CompletionStage<R>`.
- Replace `RPCResponse.forEvent` wrappers and remote subscriber helper interfaces.
- Audit target routing and timeouts; avoid blocking joins on main thread. Validate forwarding to absent servers, RPC exceptions, cancellations, player reconnections and stale data.
- Preserve the semantics from PR #273: notifications communicate state; requests ask another server to perform authoritative work.
- Verify owner-server routing for planet actions, banking, points, generator, invites/roles/settings, player teleport/chat/trade requests, and booster effects.
- Ensure `ForwardRequest<R>` classes carry their own response type; never use the event class itself as `R`.

### Part 6: Cleanup and validation (NOT STARTED)

- Remove obsolete event/forward bases and subscriber helpers from PRSkyblock, and all toolkit queue imports.
- Grep all `src/main/java` for: `ProtocolEventBus`, `com.planetrealms.protocol.event.`, `com.planetrealms.toolkit.message_queue`, `getRemoteEventBus`, `getProxyEventBus`, `RabbitEventBus`, `RPCEvent`, `RPCResponse`, `PRRemoteListener`, `RemoteEventSubscriber`, `postToUpstream`, `postToServerAndWaitForResponse`. No occurrences should remain except migration documentation.
- Rebuild and publish local SNAPSHOT dependencies in order: PREvents -> PRProtocol -> PRToolkit (if required) -> PRSkyblock; PRProxy already merged.
- Compile PRSkyblock with Gradle and **Java 25** and fix every error; do not call this complete until the build runs successfully.
- Integration-test RabbitMQ routing on two or more backends plus a proxy, startup/shutdown/restart/reconnect, player join/switch, planet creation/load, auction purchase/history/claim, global booster sync, and trade settlement.
- Check no messages are lost during startup: register all handlers before the two consumers start; rehydrate durable snapshots before accepting player traffic.
- Clean up obsolete PRToolkit `message_queue` separately only after confirming no remaining consumers.

## Source-entry points and pitfalls

- `src/main/java/com/planetrealms/skyblock/PRSkyblock.java`: connection, two queue declarations, communicator startup/registration.
- `server/ServerStartupManager.java`: old upstream RPC to switch in Part 2.
- `planet/listener/downstream/`, `player/listener/downstream/`, `server/downstream/listener/`: proxy-origin handlers.
- `auction_house/downstream/listener/`, `booster/downstream/listener/`, `trade/listener/downstream/`: proxy-owned systems from PR #304.
- `planet/remote/`, `player/remote/`, `server/remote/`, `trade/remote/`: backend synchronization/request hierarchy.
- `com.planetrealms.protocol.annotation.reflection.PRCommunicationReflection.registerBackend(...)` scans annotated handlers at startup; no manual handler registration list is required.
- Any new handler must be a **concrete class with a public no-arg constructor**, directly implementing the matching generic handler contract. The reflection code validates handler generic types and request response types; mismatches fail startup.
- PRProtocol's `BackendCommunicator` validates sender identity/direction. Backend message classes must extend the correct sealed direction subtype. Protocol's Gson-based deserialization may skip Java constructors; `validateOrigin()` runs on receipt.
- Don't modify merged PREvents/PRProtocol/PRProxy main unless there is a verified API defect.

## Handover to a new agent

1. Read **this file and PR #304 description**, then inspect the current `feature/proxy-owned-auctions` head and PR #273. Do not start from PRSkyblock `main`.
2. Inspect actual merged PRProtocol/PREvents source and signatures, not assumptions from old `Remote*Event` code or old chats.
3. Continue from the FIRST unchecked part above. After each part, push only to the existing PR #304 head branch with expected-SHA protection; do not create a new PR.
4. Update BOTH this file and the PR description with completed part, commit hashes, blockers, test outcomes and next handover steps.
5. No backwards compatibility with old backend events/wire types is required. Preserve established business logic, particularly proxy-owned auction/booster/trade features.
6. Do not merge/deploy until all parts compile and are tested; the intermediate stack intentionally contains obsolete callers.

