package gg.mylittleplanet.skyblock.planet.remote.listener;

import gg.mylittleplanet.event.impl.rabbitmq.rpc.RPCResponse;
import gg.mylittleplanet.protocol.annotation.MLPRemoteListener;
import gg.mylittleplanet.skyblock.planet.data.PlanetData;
import gg.mylittleplanet.skyblock.planet.data.PlanetDataManager;
import gg.mylittleplanet.skyblock.planet.remote.PlanetEventRPCSubscriber;
import gg.mylittleplanet.skyblock.planet.remote.event.RemotePlanetBankSetBalanceEvent;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;
import java.util.concurrent.CompletableFuture;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@MLPRemoteListener(RemotePlanetBankSetBalanceEvent.class)
public class RemotePlanetBankSetBalanceListener implements PlanetEventRPCSubscriber<RemotePlanetBankSetBalanceEvent> {
    private final PlanetDataManager planetDataManager = INSTANCE.getPlanetDataManager();

    @Override
    public @NotNull CompletableFuture<RPCResponse<?>> onEventInternal(@NotNull RemotePlanetBankSetBalanceEvent event) {
        final UUID planetId = event.getPlanetId();
        final long amount = event.getAmount();

        final PlanetData planetData = planetDataManager.getFromCache(planetId);
        planetData.setBankBalance(amount);

        return CompletableFuture.completedFuture(RPCResponse.forEvent(event, true));
    }
}