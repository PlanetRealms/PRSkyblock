package com.planetrealms.skyblock.planet.remote.listener.player.tag;

import com.planetrealms.protocol.annotation.PRNotificationListener;
import com.planetrealms.protocol.communication.NotificationHandler;
import com.planetrealms.skyblock.planet.data.PlanetDataManager;
import com.planetrealms.skyblock.planet.remote.event.tag.RemotePlanetSetPlanetTagEvent;
import org.jetbrains.annotations.NotNull;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@PRNotificationListener(RemotePlanetSetPlanetTagEvent.class)
public class RemotePlanetSetPlanetTagHandler implements NotificationHandler<RemotePlanetSetPlanetTagEvent> {
    private final PlanetDataManager planetDataManager = INSTANCE.getPlanetDataManager();

    @Override
    public void handle(@NotNull RemotePlanetSetPlanetTagEvent event) {
        this.planetDataManager.setCachedPlanetTag(event.getPlanetId(), event.getTag());
    }
}
