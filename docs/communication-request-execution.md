# PRSkyblock request execution — review guide

This document describes the proposal in branch `refactor/centralize-backend-request-execution`.
The migration to typed PRProtocol messages is already merged. This change is about how
**application code uses** those messages, not about changing RabbitMQ routing.

## Responsibilities

- **PRProtocol** owns message types, direction contracts, and incoming-handler registration.
- **BackendRequestExecutor** (owned by `PRSkyblock`) owns backend/proxy RPC dispatch,
  local-vs-remote selection, and error/negative-reply observation.
- **RequestContext<R>** describes the log category, operation and acceptance predicate.
  `positiveReply` treats `Boolean.TRUE` as success; `anyReply` logs transport failures
  without making assumptions about typed business results.
- **Domain services** own the actual operation. `PlanetTagService`,
  `PlanetInviteService` and `PlanetMemberKickService` demonstrate the approach.
- **@PRRequestListener adapters** only invoke the domain's *local* operation.
  They never call other handlers, and never forward the same incoming RPC again.
- **Commands and GUIs** call domain operations, not RPC handler constructors.

## Code style

New service and request-executor classes use `@NotNullByDefault` to keep
signatures readable. Mark genuine nullable values with `@Nullable` and avoid
redundant `Objects.requireNonNull` calls on annotated non-null parameters.
The annotations document the contract; they do not enforce it at runtime.


Cache the `BackendRequestExecutor` in a descriptively named `final` field
in each class that uses it, instead of calling `INSTANCE.getBackendRequestExecutor()`
at individual RPC call sites. Follow the same convention for other collaborators
used repeatedly. Prefer constructor injection when the class already receives
`PRSkyblock`; command executors use upper-case static fields.

`PRSkyblock` constructs its `BackendRequestExecutor` in a `final` field
initializer, before manager construction, so managers such as `PRPlayerManager`
can safely cache it. `PREconomyType` is a special case: because an enum can be
loaded before plugin startup, it caches the executor in a nested lazy holder
which initializes only on first use.

Be mindful of initialization order: `BackendRequestExecutor` is created
as an eager `final` field on the plugin instance, but `BackendCommunicator` is
created later in `initializeMessageQueue()`. Classes instantiated before the communication
queue is initialized must not cache `getCommunicator()` in a field, or they
could retain a `null` reference.

## Example

```java
return plugin.getBackendRequestExecutor().execute(
        server,
        new PlanetSetPlanetTagRequest(planetId, tag),
        () -> setTagLocally(planetId, tag),
        RequestContext.positiveReply(
                DebugSourceImpl.PLANET_TAG,
                "set planet tag for " + planetId
        )
);
```

The incoming request handler calls `setTagLocally` directly, bypassing routing
but reusing the identical domain implementation. The executor does not choose
which server *owns* the planet: that is a domain decision. It also does not
automatically schedule Bukkit work; each local operation chooses main-thread
or asynchronous execution via `TaskScheduler.supplySync(plugin, supplier)`
for Bukkit main-thread operations and `TaskScheduler.supplyAsync(plugin, supplier)`
for background operations. Both methods complete a future; `supplySync` executes
immediately if the current thread is already the main thread.

Callers can compose the returned `CompletableFuture<R>`. The executor logs
failures but **does not swallow exceptions** or translate ambiguous timeouts
to a false reply. The no-context `forward` and `requestProxy` overloads are
migration-friendly transport wrappers; domain services should prefer explicit
`RequestContext<R>` and Boolean acceptance policies where relevant.

## Changes covered in this PR

1. All known PRSkyblock backend-to-backend and backend-to-proxy RPC call sites
   now use the application-owned executor instead of invoking the typed
   communicator's RPC methods directly.
2. Old standalone `ForwardRequestMonitor`, `PlanetTagForwarder` and
   `PlanetInviteSyncForwarder` classes are removed.
3. Tag commands notify success only when the tag request succeeded, and bulk
   tag removal reports its counts after receiving all operation results.
4. Tag request completion now waits for the database save result, including
   when the request arrives from RabbitMQ.
5. Planet invite synchronization and planet member kicking use domain
   services rather than directly constructed request handlers.
6. ArchUnit rules fail the test build if game code directly calls the
   `BackendCommunicator` RPC methods or depends on registered request
   handler implementations from outside listener packages.

## Intentionally not changed / remaining risks

- This is **not** a transaction or exactly-once delivery layer. RPC timeout
  does not prove non-execution; financial/item/point operations still need
  operation IDs and idempotency.
- The existing planet kick flow has two independent phases (planet data and
  player data). Player-side completion is not yet part of an atomic result,
  and its notifications still follow the existing game behaviour.
- Planet tag changes emit normal remote planet-data notifications during
  mutation. The new service waits for the save before acknowledging success,
  but this does not make the database write and notifications atomic.
- Some migrated call sites still attach their own response or error handlers.
  They can be simplified in follow-up changes without touching transport.
- Domain ownership discovery remains in existing PlanetManager and caller
  pathways for now. Moving all ownership resolution into services is a
  separate, broader refactor.

## Validation / review

Run `./gradlew test compileJava` with the locally published
`com.planetrealms:PRToolkit-all:0.3-SNAPSHOT` and the configured Paper dev
bundle. Then test with a proxy and at least two backends:
local and remote tag set/remove/steal, invitations, kick, a Boolean rejection,
a backend timeout, and proxy restart. Gradle compilation is **not equivalent**
to end-to-end RabbitMQ verification.

No backwards-compatible forwarding wrappers are retained.

## Cross-repository dependency

The shared `TaskScheduler.supplyAsync()` method was merged in
[PRToolkit #43](https://github.com/PlanetRealms/PRToolkit/pull/43).
The `TaskScheduler.supplySync()` addition is in
[PRToolkit #44](https://github.com/PlanetRealms/PRToolkit/pull/44).

Merge/publish PRToolkit #44 with the same `0.3-SNAPSHOT` Maven coordinate
**before** building or merging this PRSkyblock branch. Both generic scheduling
helpers now live in Toolkit, and `ForwardRequestExecution` is deleted from
PRSkyblock.
