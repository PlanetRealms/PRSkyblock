package com.planetrealms.skyblock.planet.region;

import com.planetrealms.skyblock.PRSkyblock;
import com.planetrealms.skyblock.planet.PlanetInstance;
import com.planetrealms.skyblock.planet.PlanetManager;
import com.planetrealms.skyblock.planet.remote.RemotePlanetData;
import com.planetrealms.toolkit.task.TaskScheduler;
import org.jetbrains.annotations.NotNullByDefault;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;
import java.util.concurrent.CompletableFuture;

/**
 * Authoritative region unlock operation, shared by the GUI and incoming RPC
 * listener. The listener adapts the request; it never owns business logic.
 */
@NotNullByDefault
public final class PlanetRegionUnlockService {
    private final PRSkyblock plugin;
    private final PlanetManager planetManager;
    private final TaskScheduler taskScheduler;

    public PlanetRegionUnlockService(PRSkyblock plugin) {
        this.plugin = plugin;
        this.planetManager = plugin.getPlanetManager();
        this.taskScheduler = plugin.getTaskScheduler();
    }

    public CompletableFuture<@Nullable RemotePlanetData> unlock(
            UUID playerId,
            UUID planetId,
            String regionId
    ) {
        return planetManager.resolveLocalPlanetInstanceAsync(null, planetId)
                .thenCompose(instance -> instance == null
                        ? CompletableFuture.completedFuture(null)
                        : this.unlock(instance, playerId, regionId)
                );
    }

    public CompletableFuture<@Nullable RemotePlanetData> unlock(
            PlanetInstance instance,
            UUID playerId,
            String regionId
    ) {
        return taskScheduler.supplySync(plugin, () -> {
            if (!instance.getPlanetData().isMember(playerId, true)
                    || !instance.unlockRegion(regionId, false))
                return null;

            return RemotePlanetData.of(instance);
        });
    }
}
