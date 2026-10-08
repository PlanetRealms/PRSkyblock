package com.planetrealms.skyblock.booster.remote.listener;

import com.planetrealms.protocol.annotation.PRRemoteListener;
import com.planetrealms.protocol.logging.DebugSourceImpl;
import com.planetrealms.skyblock.booster.BoosterManager;
import com.planetrealms.skyblock.booster.remote.event.RemoteBoosterRemoveEvent;
import com.planetrealms.skyblock.planet.data.PlanetData;
import com.planetrealms.skyblock.planet.data.PlanetDataManager;
import com.planetrealms.skyblock.player.PRPlayer;
import com.planetrealms.skyblock.player.PRPlayerManager;
import com.planetrealms.skyblock.server.remote.SkyblockRemoteEventSubscriber;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

import static com.planetrealms.skyblock.PRSkyblock.DEBUG_LOGGER;
import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@PRRemoteListener(RemoteBoosterRemoveEvent.class)
public class RemoteBoosterRemoveListener implements SkyblockRemoteEventSubscriber<RemoteBoosterRemoveEvent> {
    private final BoosterManager boosterManager = INSTANCE.getBoosterManager();
    private final PlanetDataManager planetDataManager = INSTANCE.getPlanetDataManager();
    private final PRPlayerManager playerManager = INSTANCE.getPlayerManager();

    @Override
    public void onEventInternal(@NotNull RemoteBoosterRemoveEvent event) {
        final UUID boosterId = event.getBoosterId();

        // if it's planet or player type then this server holds the data
        switch (event.getBoosterTarget()) {
            case GLOBAL -> this.boosterManager.removeFromCache(boosterId);
            case PLANET -> {
                final PlanetData planetData = this.planetDataManager.getFromCache(event.getTargetId()); // target is not null if it's a planet type
                if (planetData == null) {
                    DEBUG_LOGGER.error(
                            DebugSourceImpl.PLANET_EVENTS,
                            "Could not remove booster " + boosterId + " from planet " + event.getTargetId() + " because planet data is null in cache"
                    );
                    return;
                }

                planetData.removeBooster(boosterId);
                this.planetDataManager.saveValue(planetData);
            }
            case PLAYER -> {
                final PRPlayer prPlayer = this.playerManager.getFromCache(event.getTargetId());
                if (prPlayer == null) {
                    DEBUG_LOGGER.error(
                            DebugSourceImpl.PLANET_EVENTS,
                            "Could not remove booster " + boosterId + " from player " + event.getTargetId() + " because player data is null in cache"
                    );
                    return;
                }

                prPlayer.getBoosters().removeIf(booster -> booster.getUuid().equals(boosterId));
            }
        }
    }
}
