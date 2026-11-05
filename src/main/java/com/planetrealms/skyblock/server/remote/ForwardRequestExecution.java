package com.planetrealms.skyblock.server.remote;

import com.planetrealms.toolkit.task.Tasks;
import org.bukkit.Bukkit;
import org.jetbrains.annotations.NotNullByDefault;

import java.util.concurrent.CompletableFuture;
import java.util.function.Supplier;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

/** Execute backend RPC work on the Bukkit main thread and respond only after it completes. */
@NotNullByDefault
public final class ForwardRequestExecution {
    private ForwardRequestExecution() {
    }

    public static <R> CompletableFuture<R> onMainThread(Supplier<R> action) {
        if (Bukkit.isPrimaryThread()) {
            try {
                return CompletableFuture.completedFuture(action.get());
            } catch (Exception error) {
                return CompletableFuture.failedFuture(error);
            }
        }

        final CompletableFuture<R> response = new CompletableFuture<>();
        try {
            INSTANCE.getTaskScheduler().schedule(Tasks.sync(INSTANCE, _ -> {
                try {
                    response.complete(action.get());
                } catch (Exception error) {
                    response.completeExceptionally(error);
                }
            }));
        } catch (Exception error) {
            response.completeExceptionally(error);
        }
        return response;
    }

}
