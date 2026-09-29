## 2025-05-18 - Remote RPC Event Validation & Caller Rollback

**Learning:** Remote RPC event listeners (`RemotePlanetPlayerInviteAcceptListener`, `RemotePlanetPlayerInviteRemoveListener`, `RemotePlanetPlayerInviteSentListener`, `RemotePlanetBankSetBalanceListener`) in this codebase previously assumed target `PlanetData` was present in cache and unconditionally returned `RPCResponse.forEvent(event, true)` regardless of whether internal operations (`handleInviteAccept`, `handleDeInvite`) succeeded or threw an exception. Returning `true` unconditionally tricks the originating server into assuming remote mutation succeeded, leading to cross-server state desynchronization (e.g., local player profile setting `memberPlanet` without the remote planet's `PlanetData` adding the member).

**Action:** Whenever working with Remote RPC Events:
1. Ensure the remote listener checks that target `PlanetData` is not null in cache before executing mutations.
2. Propagate internal boolean results (or caught exception status) directly to `RPCResponse.forEvent(event, result)` instead of hardcoding `true`.
3. Ensure caller-side executors (such as `PlanetJoinCmdExecutor`) roll back speculative local state changes (e.g., resetting `player.setMemberPlanet(null)`) when the RPC response is `false` or completes exceptionally.
