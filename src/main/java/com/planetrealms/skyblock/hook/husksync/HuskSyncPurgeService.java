package com.planetrealms.skyblock.hook.husksync;

import net.william278.husksync.api.HuskSyncAPI;
import org.jetbrains.annotations.NotNullByDefault;

import java.util.List;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

@NotNullByDefault
public class HuskSyncPurgeService {

    public CompletableFuture<SnapshotPurgeResult> purgeSnapshots(UUID playerId) {
        return HuskSyncAPI.getInstance().getUser(playerId).thenCompose(optUser -> {
            if (optUser.isEmpty()) 
                return CompletableFuture.completedFuture(new SnapshotPurgeResult(0, 0, 0));

            final var user = optUser.get();

            return HuskSyncAPI.getInstance().getSnapshots(user).thenCompose(snapshots -> {
                if (snapshots.isEmpty()) 
                    return CompletableFuture.completedFuture(new SnapshotPurgeResult(0, 0, 0));

                List<CompletableFuture<Boolean>> deleteFutures = snapshots.stream()
                        .map(snapshot -> HuskSyncAPI.getInstance()
                                .deleteSnapshot(user, snapshot)
                                .handle((deleted, ex) -> ex == null && Boolean.TRUE.equals(deleted)))
                        .toList();

                CompletableFuture<Void> all = CompletableFuture.allOf(
                        deleteFutures.toArray(new CompletableFuture[0])
                );

                return all.thenApply(_ -> {
                    int succeeded = (int) deleteFutures.stream()
                            .map(CompletableFuture::join)
                            .filter(Boolean.TRUE::equals)
                            .count();

                    int failed = deleteFutures.size() - succeeded;

                    return new SnapshotPurgeResult(deleteFutures.size(), succeeded, failed);
                });
            });
        });
    }
}