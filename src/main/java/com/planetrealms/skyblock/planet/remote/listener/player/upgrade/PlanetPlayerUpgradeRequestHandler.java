package com.planetrealms.skyblock.planet.remote.listener.player.upgrade;

import com.planetrealms.protocol.annotation.PRRequestListener;
import com.planetrealms.protocol.communication.RequestHandler;
import com.planetrealms.protocol.logging.DebugSourceImpl;
import com.planetrealms.skyblock.planet.remote.communication.player.upgrade.PlanetPlayerUpgradeRequest;
import com.planetrealms.skyblock.planet.upgrade.PlanetUpgradeService;
import org.jetbrains.annotations.NotNullByDefault;

import java.util.concurrent.CompletableFuture;

import static com.planetrealms.skyblock.PRSkyblock.DEBUG_LOGGER;
import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

/** Adapts incoming upgrade RPCs to PlanetUpgradeService. */
@PRRequestListener(PlanetPlayerUpgradeRequest.class)
@NotNullByDefault
public final class PlanetPlayerUpgradeRequestHandler
        implements RequestHandler<PlanetPlayerUpgradeRequest, Boolean> {
    private final PlanetUpgradeService upgradeService = INSTANCE.getPlanetUpgradeService();

    @Override
    public CompletableFuture<Boolean> handle(PlanetPlayerUpgradeRequest event) {
        return upgradeService.upgrade(
                event.getPlayerId(),
                event.getPlanetId(),
                event.getPlanetUpgrade()
        ).exceptionally(error -> {
            DEBUG_LOGGER.error(
                    DebugSourceImpl.PLANET_UPGRADES,
                    "Failed to handle a planet upgrade",
                    error
            );
            return false;
        });
    }
}
