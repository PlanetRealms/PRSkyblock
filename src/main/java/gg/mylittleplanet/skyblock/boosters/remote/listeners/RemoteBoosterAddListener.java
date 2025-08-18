package gg.mylittleplanet.skyblock.boosters.remote.listeners;

import gg.mylittleplanet.event.EventSubscriber;
import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.skyblock.annotation.MLPRemoteListener;
import gg.mylittleplanet.skyblock.boosters.Booster;
import gg.mylittleplanet.skyblock.boosters.BoosterManager;
import gg.mylittleplanet.skyblock.boosters.remote.events.RemoteBoosterAddEvent;
import gg.mylittleplanet.skyblock.planet.data.PlanetData;
import gg.mylittleplanet.skyblock.planet.data.PlanetDataManager;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import org.jetbrains.annotations.NotNull;

@MLPRemoteListener(eventType = RemoteBoosterAddEvent.class)
public class RemoteBoosterAddListener implements EventSubscriber<RemoteBoosterAddEvent> {

    private final BoosterManager boosterManager = MLPSkyblock.INSTANCE.getBoosterManager();
    private final PlanetDataManager planetDataManager = MLPSkyblock.INSTANCE.getPlanetDataManager();
    private final MLPPlayerManager playerManager = MLPSkyblock.INSTANCE.getPlayerManager();

    @Override
    public void onEvent(@NotNull RemoteBoosterAddEvent event) throws Throwable {
        final Booster booster = event.getBooster();
        switch (event.getBoosterTarget()) {
            case GLOBAL -> this.boosterManager.add(booster);
            case PLANET -> {
                // if it's planet or player type then this server holds the data
                final PlanetData planetData = this.planetDataManager.get(event.getTargetId()); // target is not null if it's a planet type
                if (planetData == null) return;

                planetData.addBooster(booster);
                this.planetDataManager.saveValue(planetData);
            }
            case PLAYER -> {
                final MLPPlayer mlpPlayer = this.playerManager.get(event.getTargetId());
                mlpPlayer.getBoosters().add(booster);
            }
        }
    }
}
