package com.planetrealms.skyblock.planet.remote.listener;

import com.planetrealms.event.impl.rabbitmq.rpc.RPCResponse;
import com.planetrealms.protocol.annotation.PRRemoteListener;
import com.planetrealms.skyblock.planet.data.PlanetData;
import com.planetrealms.skyblock.planet.data.PlanetDataManager;
import com.planetrealms.skyblock.planet.remote.PlanetEventRPCSubscriber;
import com.planetrealms.skyblock.planet.remote.event.RemotePlanetBankSetBalanceEvent;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;
import java.util.concurrent.CompletableFuture;

import com.planetrealms.protocol.logging.DebugSourceImpl;

import static com.planetrealms.skyblock.PRSkyblock.DEBUG_LOGGER;
import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@PRRemoteListener(RemotePlanetBankSetBalanceEvent.class)
public class RemotePlanetBankSetBalanceListener implements PlanetEventRPCSubscriber<RemotePlanetBankSetBalanceEvent> {
    private final PlanetDataManager planetDataManager = INSTANCE.getPlanetDataManager();

    @Override
    public @NotNull CompletableFuture<RPCResponse<?>> onEventInternal(@NotNull RemotePlanetBankSetBalanceEvent event) {
        final UUID planetId = event.getPlanetId();
        final long amount = event.getAmount();

        final PlanetData planetData = planetDataManager.getFromCache(planetId);
        if (planetData == null) {
            DEBUG_LOGGER.error(
                    DebugSourceImpl.PLANET_DATA,
                    "Failed to process remote bank set balance: planet " + planetId + " not found in cache"
            );
            return CompletableFuture.completedFuture(RPCResponse.forEvent(event, false));
        }

        try {
            planetData.setBankBalance(amount);
            return CompletableFuture.completedFuture(RPCResponse.forEvent(event, true));
        } catch (Exception ex) {
            DEBUG_LOGGER.error(
                    DebugSourceImpl.PLANET_DATA,
                    "Error handling remote bank set balance for planet " + planetId,
                    ex
            );
            return CompletableFuture.completedFuture(RPCResponse.forEvent(event, false));
        }
    }
}