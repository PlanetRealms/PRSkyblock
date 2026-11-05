package com.planetrealms.skyblock.planet.remote.listener;

import com.planetrealms.protocol.annotation.PRRequestListener;
import com.planetrealms.protocol.communication.RequestHandler;
import com.planetrealms.skyblock.server.remote.ForwardRequestExecution;
import com.planetrealms.protocol.logging.DebugSourceImpl;
import com.planetrealms.skyblock.planet.data.PlanetData;
import com.planetrealms.skyblock.planet.data.PlanetDataManager;
import com.planetrealms.skyblock.planet.remote.communication.PlanetBankSetBalanceRequest;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;
import java.util.concurrent.CompletableFuture;

import static com.planetrealms.skyblock.PRSkyblock.DEBUG_LOGGER;
import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@PRRequestListener(PlanetBankSetBalanceRequest.class)
public class PlanetBankSetBalanceRequestHandler implements RequestHandler<PlanetBankSetBalanceRequest, Boolean> {
    private final PlanetDataManager planetDataManager = INSTANCE.getPlanetDataManager();

    @Override
    public @NotNull CompletableFuture<Boolean> handle(@NotNull PlanetBankSetBalanceRequest event) {
        return ForwardRequestExecution.onMainThread(() -> this.execute(event));
    }

    private boolean execute(@NotNull PlanetBankSetBalanceRequest event) {
        final UUID planetId = event.getPlanetId();
        final long amount = event.getAmount();

        final PlanetData planetData = planetDataManager.getFromCache(planetId);
        if (planetData == null) {
            DEBUG_LOGGER.error(
                    DebugSourceImpl.PLANET_INSTANCE,
                    "Could not set bank balance for planet " + planetId + " because planet data is null in cache"
            );
            return false;
        }

        try {
            planetData.setBankBalance(amount);
            return true;
        } catch (Exception ex) {
            DEBUG_LOGGER.error(
                    DebugSourceImpl.PLANET_INSTANCE,
                    "Failed to set bank balance for planet " + planetId,
                    ex
            );
            return false;
        }
    }
}