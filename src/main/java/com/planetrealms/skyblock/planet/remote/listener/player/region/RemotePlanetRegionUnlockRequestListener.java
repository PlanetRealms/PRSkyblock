package com.planetrealms.skyblock.planet.remote.listener.player.region;

import com.planetrealms.event.impl.rabbitmq.rpc.RPCResponse;
import com.planetrealms.protocol.annotation.PRRemoteListener;
import com.planetrealms.protocol.logging.DebugSourceImpl;
import com.planetrealms.skyblock.planet.PlanetInstance;
import com.planetrealms.skyblock.planet.remote.PlanetEventRPCSubscriber;
import com.planetrealms.skyblock.planet.remote.RemotePlanetData;
import com.planetrealms.skyblock.planet.remote.event.player.region.RemotePlanetRegionUnlockRequestEvent;
import com.planetrealms.toolkit.task.Tasks;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;
import java.util.concurrent.CompletableFuture;

import static com.planetrealms.skyblock.PRSkyblock.DEBUG_LOGGER;
import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@PRRemoteListener(RemotePlanetRegionUnlockRequestEvent.class)
public final class RemotePlanetRegionUnlockRequestListener implements PlanetEventRPCSubscriber<RemotePlanetRegionUnlockRequestEvent> {

    @Override
    public @NotNull CompletableFuture<RPCResponse<?>> onEventInternal(
            @NotNull RemotePlanetRegionUnlockRequestEvent event
    ) {
        return handleUnlock(event.getPlayerId(), event.getPlanetId(), event.getRegionId())
                .<RPCResponse<?>>thenApply(result -> RPCResponse.forEvent(event, result))
                .exceptionally(error -> {
                    DEBUG_LOGGER.error(
                            DebugSourceImpl.PLANET_UPGRADES,
                            "Failed to handle forwarded region unlock " + event.getRegionId()
                                    + " for planet " + event.getPlanetId(),
                            error
                    );
                    return RPCResponse.forEvent(event, null);
                });
    }

    public static @NotNull CompletableFuture<@Nullable RemotePlanetData> handleUnlock(
            @NotNull UUID playerId,
            @NotNull UUID planetId,
            @NotNull String regionId
    ) {
        return INSTANCE.getPlanetManager().resolveLocalPlanetInstanceAsync(null, planetId)
                .thenCompose(instance -> instance == null
                        ? CompletableFuture.completedFuture(null)
                        : handleUnlock(instance, playerId, regionId)
                );
    }

    public static @NotNull CompletableFuture<@Nullable RemotePlanetData> handleUnlock(
            @NotNull PlanetInstance instance,
            @NotNull UUID playerId,
            @NotNull String regionId
    ) {
        final CompletableFuture<RemotePlanetData> result = new CompletableFuture<>();
        INSTANCE.getTaskScheduler().schedule(Tasks.sync(INSTANCE, _ -> {
            try {
                if (!instance.getPlanetData().getMembersUUIDs(true).contains(playerId) 
                        || !instance.unlockRegion(regionId, false)
                ) {
                    result.complete(null);
                    return;
                }
                result.complete(RemotePlanetData.of(instance));
            } catch (Exception error) {
                result.completeExceptionally(error);
            }
        }));
        return result;
    }
}
