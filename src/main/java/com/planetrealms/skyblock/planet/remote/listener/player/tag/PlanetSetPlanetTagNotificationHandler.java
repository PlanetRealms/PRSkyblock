package com.planetrealms.skyblock.planet.remote.listener.player.tag;

import com.planetrealms.protocol.annotation.PRNotificationListener;
import com.planetrealms.protocol.communication.NotificationHandler;
import com.planetrealms.skyblock.planet.data.PlanetDataManager;
import com.planetrealms.skyblock.planet.remote.communication.tag.PlanetSetPlanetTagNotification;
import org.jetbrains.annotations.NotNull;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@PRNotificationListener(PlanetSetPlanetTagNotification.class)
public class PlanetSetPlanetTagNotificationHandler implements NotificationHandler<PlanetSetPlanetTagNotification> {
    private final PlanetDataManager planetDataManager = INSTANCE.getPlanetDataManager();

    @Override
    public void handle(@NotNull PlanetSetPlanetTagNotification event) {
        this.planetDataManager.setCachedPlanetTag(event.getPlanetId(), event.getTag());
    }
}
