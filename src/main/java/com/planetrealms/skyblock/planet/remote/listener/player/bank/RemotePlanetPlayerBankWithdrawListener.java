package com.planetrealms.skyblock.planet.remote.listener.player.bank;

import com.planetrealms.protocol.annotation.PRRemoteListener;
import com.planetrealms.protocol.logging.DebugSourceImpl;
import com.planetrealms.skyblock.planet.data.PlanetData;
import com.planetrealms.skyblock.planet.data.PlanetDataManager;
import com.planetrealms.skyblock.planet.remote.PlanetEventSubscriber;
import com.planetrealms.skyblock.planet.remote.event.player.bank.RemotePlanetPlayerBankWithdrawEvent;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

import static com.planetrealms.skyblock.PRSkyblock.DEBUG_LOGGER;
import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@PRRemoteListener(RemotePlanetPlayerBankWithdrawEvent.class)
public class RemotePlanetPlayerBankWithdrawListener implements PlanetEventSubscriber<RemotePlanetPlayerBankWithdrawEvent> {
    private final PlanetDataManager planetDataManager = INSTANCE.getPlanetDataManager();

    @Override
    public void onEventInternal(@NotNull RemotePlanetPlayerBankWithdrawEvent event) {
        final UUID planetId = event.getPlanetId();
        final long amount = event.getAmount();

        final PlanetData planetData = planetDataManager.getFromCache(planetId);
        if (planetData == null) {
            DEBUG_LOGGER.error(
                    DebugSourceImpl.PLANET_EVENTS,
                    "Could not withdraw from bank for planet " + planetId + " because planet data is null in cache"
            );
            return;
        }

        planetData.withdrawFromBank(amount);
    }
}