package com.planetrealms.skyblock.planet.remote.communication.tag;

import com.planetrealms.skyblock.planet.remote.communication.PlanetNotification;
import lombok.Getter;
import org.jetbrains.annotations.NotNullByDefault;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

/**
 * Notifies other servers that a planet tag was changed on its hosting server.
 */
@Getter
@NotNullByDefault
public class PlanetSetPlanetTagNotification extends PlanetNotification {
    private final @Nullable String tag;

    public PlanetSetPlanetTagNotification(UUID planetId, @Nullable String tag) {
        super(planetId);
        this.tag = tag;
    }
}
