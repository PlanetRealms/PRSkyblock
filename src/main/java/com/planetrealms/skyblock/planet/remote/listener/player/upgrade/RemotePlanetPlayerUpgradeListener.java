package com.planetrealms.skyblock.planet.remote.listener.player.upgrade;

import com.planetrealms.event.impl.rabbitmq.rpc.RPCResponse;
import com.planetrealms.protocol.logging.DebugSourceImpl;
import com.planetrealms.protocol.annotation.PRRemoteListener;
import com.planetrealms.skyblock.planet.PlanetManager;
import com.planetrealms.skyblock.planet.data.PlanetData;
import com.planetrealms.skyblock.planet.remote.PlanetEventRPCSubscriber;
import com.planetrealms.skyblock.planet.remote.event.player.upgrade.RemotePlanetPlayerUpgradeEvent;
import com.planetrealms.skyblock.planet.upgrade.PlanetUpgrade;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;
import java.util.concurrent.CompletableFuture;

import static com.planetrealms.skyblock.PRSkyblock.DEBUG_LOGGER;
import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@PRRemoteListener(RemotePlanetPlayerUpgradeEvent.class)
public class RemotePlanetPlayerUpgradeListener implements PlanetEventRPCSubscriber<RemotePlanetPlayerUpgradeEvent> {
    private static final PlanetManager PLANET_MANAGER = INSTANCE.getPlanetManager();

    @Override
    public @NotNull CompletableFuture<RPCResponse<?>> onEventInternal(@NotNull RemotePlanetPlayerUpgradeEvent event) {
        final UUID playerId = event.getPlayerId();
        final UUID planetId = event.getPlanetId();
        final PlanetUpgrade upgrade = event.getPlanetUpgrade();

        return handleUpgrade(playerId, planetId, upgrade)
                .<RPCResponse<?>>thenCompose(upgradeResult -> CompletableFuture.completedFuture(RPCResponse.forEvent(event, upgradeResult)))
                .exceptionally(ex -> {
                    DEBUG_LOGGER.error(
                            DebugSourceImpl.PLANET_UPGRADES,
                            "Failed to handle a planet upgrade",
                            ex
                    );
                    return RPCResponse.forEvent(event, false);
                });
    }

    public static CompletableFuture<Boolean> handleUpgrade(UUID playerId, UUID planetId, PlanetUpgrade upgrade) {
        return PLANET_MANAGER.resolveLocalPlanetInstanceAsync(null, planetId)
                    .thenCompose(planetInstance -> {
                        if (planetInstance == null)
                            return CompletableFuture.completedFuture(false);
                        
                        final PlanetData planetData = planetInstance.getPlanetData();
                        if (upgrade == PlanetUpgrade.LEVEL)
                            return planetInstance.upgradeIslandSizeAsync(playerId);
                        
                        final boolean upgraded = planetData.getUpgrades().upgrade(upgrade);
                        if (upgraded) {
                            planetData.postRemoteChange();
                        }
                        return CompletableFuture.completedFuture(upgraded);
                    })
                    .exceptionally(ex -> {
                        DEBUG_LOGGER.error(
                                DebugSourceImpl.PLANET_UPGRADES,
                                "Failed to handle a planet upgrade",
                                ex
                        );
                        return false;
                    });
    }
}