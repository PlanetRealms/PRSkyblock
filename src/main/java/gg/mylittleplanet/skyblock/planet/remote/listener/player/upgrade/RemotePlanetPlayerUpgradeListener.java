package gg.mylittleplanet.skyblock.planet.remote.listener.player.upgrade;

import gg.mylittleplanet.event.impl.rabbitmq.rpc.RPCResponse;
import gg.mylittleplanet.protocol.DebugSourceImpl;
import gg.mylittleplanet.protocol.annotation.MLPRemoteListener;
import gg.mylittleplanet.skyblock.planet.PlanetManager;
import gg.mylittleplanet.skyblock.planet.data.PlanetData;
import gg.mylittleplanet.skyblock.planet.remote.PlanetEventRPCSubscriber;
import gg.mylittleplanet.skyblock.planet.remote.event.player.upgrade.RemotePlanetPlayerUpgradeEvent;
import gg.mylittleplanet.skyblock.planet.upgrade.PlanetUpgrade;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;
import java.util.concurrent.CompletableFuture;

import static gg.mylittleplanet.skyblock.MLPSkyblock.DEBUG_LOGGER;
import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@MLPRemoteListener(RemotePlanetPlayerUpgradeEvent.class)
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
                        
                        return CompletableFuture.completedFuture(planetData.getUpgrades().upgrade(upgrade));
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