package com.planetrealms.skyblock.planet.upgrade;

import com.planetrealms.skyblock.PRSkyblock;
import com.planetrealms.skyblock.planet.PlanetManager;
import com.planetrealms.toolkit.task.TaskScheduler;
import org.jetbrains.annotations.NotNullByDefault;

import java.util.UUID;
import java.util.concurrent.CompletableFuture;

/**
 * Local authoritative upgrade operation. Both the GUI and the incoming
 * request handler call this service, rather than invoking each other.
 */
@NotNullByDefault
public final class PlanetUpgradeService {
    private final PRSkyblock plugin;
    private final PlanetManager planetManager;
    private final TaskScheduler taskScheduler;

    public PlanetUpgradeService(PRSkyblock plugin) {
        this.plugin = plugin;
        this.planetManager = plugin.getPlanetManager();
        this.taskScheduler = plugin.getTaskScheduler();
    }

    public CompletableFuture<Boolean> upgrade(
            UUID playerId,
            UUID planetId,
            PlanetUpgrade upgrade
    ) {
        return planetManager.resolveLocalPlanetInstanceAsync(null, planetId)
                .thenCompose(instance -> instance == null
                        ? CompletableFuture.completedFuture(false)
                        : taskScheduler.supplySync(plugin, () ->
                                instance.getPlanetData().upgrade(upgrade)
                        )
                );
    }
}
