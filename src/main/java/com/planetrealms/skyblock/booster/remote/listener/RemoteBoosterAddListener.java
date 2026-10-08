package com.planetrealms.skyblock.booster.remote.listener;

import com.planetrealms.protocol.annotation.PRRemoteListener;
import com.planetrealms.protocol.logging.DebugSourceImpl;
import com.planetrealms.skyblock.booster.Booster;
import com.planetrealms.skyblock.booster.BoosterManager;
import com.planetrealms.skyblock.booster.remote.event.RemoteBoosterAddEvent;
import com.planetrealms.skyblock.planet.data.PlanetData;
import com.planetrealms.skyblock.planet.data.PlanetDataManager;
import com.planetrealms.skyblock.player.PRPlayer;
import com.planetrealms.skyblock.player.PRPlayerManager;
import com.planetrealms.skyblock.server.remote.SkyblockRemoteEventSubscriber;
import org.jetbrains.annotations.NotNull;

import static com.planetrealms.skyblock.PRSkyblock.DEBUG_LOGGER;
import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@PRRemoteListener(RemoteBoosterAddEvent.class)
public class RemoteBoosterAddListener implements SkyblockRemoteEventSubscriber<RemoteBoosterAddEvent> {
    private final BoosterManager boosterManager = INSTANCE.getBoosterManager();
    private final PlanetDataManager planetDataManager = INSTANCE.getPlanetDataManager();
    private final PRPlayerManager playerManager = INSTANCE.getPlayerManager();

    @Override
    public void onEventInternal(@NotNull RemoteBoosterAddEvent event) {
        final Booster booster = event.getBooster();

        // if it's planet or player type then this server holds the data
        switch (event.getBoosterTarget()) {
            case GLOBAL -> this.boosterManager.add(booster);
            case PLANET -> {
                final PlanetData planetData = this.planetDataManager.getFromCache(event.getTargetId()); // target is not null if it's a planet type
                if (planetData == null) {
                    DEBUG_LOGGER.error(
                            DebugSourceImpl.PLANET_EVENTS,
                            "Could not add booster to planet " + event.getTargetId() + " because planet data is null in cache"
                    );
                    return;
                }

                planetData.addBooster(booster);
                this.planetDataManager.saveValue(planetData);
            }
            case PLAYER -> {
                final PRPlayer prPlayer = this.playerManager.getFromCache(event.getTargetId());
                if (prPlayer == null) {
                    DEBUG_LOGGER.error(
                            DebugSourceImpl.PLANET_EVENTS,
                            "Could not add booster to player " + event.getTargetId() + " because player data is null in cache"
                    );
                    return;
                }

                prPlayer.getBoosters().add(booster);
            }
        }
    }
}
