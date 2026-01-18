package gg.mylittleplanet.skyblock.booster.remote.listener;

import gg.mylittleplanet.skyblock.annotation.MLPRemoteListener;
import gg.mylittleplanet.skyblock.booster.Booster;
import gg.mylittleplanet.skyblock.booster.BoosterManager;
import gg.mylittleplanet.skyblock.booster.remote.event.RemoteBoosterAddEvent;
import gg.mylittleplanet.skyblock.planet.data.PlanetData;
import gg.mylittleplanet.skyblock.planet.data.PlanetDataManager;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import gg.mylittleplanet.skyblock.server.remote.SkyblockRemoteEventSubscriber;
import org.jetbrains.annotations.NotNull;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@MLPRemoteListener(RemoteBoosterAddEvent.class)
public class RemoteBoosterAddListener implements SkyblockRemoteEventSubscriber<RemoteBoosterAddEvent> {
    private final BoosterManager boosterManager = INSTANCE.getBoosterManager();
    private final PlanetDataManager planetDataManager = INSTANCE.getPlanetDataManager();
    private final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();

    @Override
    public void onEventInternal(@NotNull RemoteBoosterAddEvent event) {
        final Booster booster = event.getBooster();

        // if it's planet or player type then this server holds the data
        switch (event.getBoosterTarget()) {
            case GLOBAL -> this.boosterManager.add(booster);
            case PLANET -> {
                final PlanetData planetData = this.planetDataManager.getFromCache(event.getTargetId()); // target is not null if it's a planet type
                planetData.addBooster(booster);
                this.planetDataManager.saveValue(planetData);
            }
            case PLAYER -> {
                final MLPPlayer mlpPlayer = this.playerManager.getFromCache(event.getTargetId());
                mlpPlayer.getBoosters().add(booster);
            }
        }
    }
}
