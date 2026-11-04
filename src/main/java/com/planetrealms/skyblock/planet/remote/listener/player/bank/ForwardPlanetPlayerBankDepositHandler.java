package com.planetrealms.skyblock.planet.remote.listener.player.bank;

import com.planetrealms.protocol.annotation.PRRequestListener;
import com.planetrealms.protocol.communication.RequestHandler;
import com.planetrealms.skyblock.server.remote.ForwardRequestExecution;
import com.planetrealms.protocol.logging.DebugSourceImpl;
import com.planetrealms.skyblock.planet.data.PlanetData;
import com.planetrealms.skyblock.planet.data.PlanetDataManager;
import com.planetrealms.skyblock.planet.remote.event.player.bank.ForwardPlanetPlayerBankDepositEvent;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;
import java.util.concurrent.CompletableFuture;

import static com.planetrealms.skyblock.PRSkyblock.DEBUG_LOGGER;
import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@PRRequestListener(ForwardPlanetPlayerBankDepositEvent.class)
public class ForwardPlanetPlayerBankDepositHandler implements RequestHandler<ForwardPlanetPlayerBankDepositEvent, Boolean> {
    private final PlanetDataManager planetDataManager = INSTANCE.getPlanetDataManager();

    @Override
    public @NotNull CompletableFuture<Boolean> handle(@NotNull ForwardPlanetPlayerBankDepositEvent event) {
        return ForwardRequestExecution.onMainThread(() -> this.execute(event));
    }

    private boolean execute(@NotNull ForwardPlanetPlayerBankDepositEvent event) {
        final UUID planetId = event.getPlanetId();
        final long amount = event.getAmount();

        final PlanetData planetData = planetDataManager.getFromCache(planetId);
        if (planetData == null) {
            DEBUG_LOGGER.error(
                    DebugSourceImpl.PLANET_EVENTS,
                    "Could not deposit to bank for planet " + planetId + " because planet data is null in cache"
            );
            return false;
        }

        try {
            final boolean success = planetData.depositToBank(amount);
            return success;
        } catch (Exception ex) {
            DEBUG_LOGGER.error(
                    DebugSourceImpl.PLANET_EVENTS,
                    "Failed to deposit to bank for planet " + planetId,
                    ex
            );
            return false;
        }
    }
}
