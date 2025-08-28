package gg.mylittleplanet.skyblock.booster.remote.listener;

import gg.mylittleplanet.event.EventSubscriber;
import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.skyblock.annotation.MLPRemoteListener;
import gg.mylittleplanet.skyblock.booster.BoosterManager;
import gg.mylittleplanet.skyblock.booster.remote.event.RemoteBoosterRemoveEvent;
import gg.mylittleplanet.skyblock.planet.data.PlanetData;
import gg.mylittleplanet.skyblock.planet.data.PlanetDataManager;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

@MLPRemoteListener(eventType = RemoteBoosterRemoveEvent.class)
public class RemoteBoosterRemoveListener implements EventSubscriber<RemoteBoosterRemoveEvent> {

    private final BoosterManager boosterManager = MLPSkyblock.INSTANCE.getBoosterManager();
    private final PlanetDataManager planetDataManager = MLPSkyblock.INSTANCE.getPlanetDataManager();
    private final MLPPlayerManager playerManager = MLPSkyblock.INSTANCE.getPlayerManager();

    @Override
    public void onEvent(@NotNull RemoteBoosterRemoveEvent event) throws Throwable {
        final UUID boosterId = event.getBoosterId();

        // if it's planet or player type then this server holds the data
        switch (event.getBoosterTarget()) {
            case GLOBAL -> this.boosterManager.removeFromCache(boosterId);
            case PLANET -> {
                final PlanetData planetData = this.planetDataManager.getFromCache(event.getTargetId()); // target is not null if it's a planet type
                if (planetData == null) return;

                planetData.removeBooster(boosterId);
                this.planetDataManager.saveValue(planetData);
            }
            case PLAYER -> {
                final MLPPlayer mlpPlayer = this.playerManager.getFromCache(event.getTargetId());
                mlpPlayer.getBoosters().removeIf(booster -> booster.getUuid().equals(boosterId));
            }
        }
    }
}
