package com.planetrealms.skyblock.planet.remote.event.tag;

import com.planetrealms.skyblock.planet.remote.event.RemotePlanetEvent;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

/**
 * Notifies other servers that a planet tag was changed on its hosting server.
 */
@Getter
public class RemotePlanetSetPlanetTagEvent extends RemotePlanetEvent {
    private final @Nullable String tag;

    public RemotePlanetSetPlanetTagEvent(@NotNull UUID planetId, @Nullable String tag) {
        super(planetId);
        this.tag = tag;
    }
}
