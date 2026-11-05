package com.planetrealms.skyblock.planet.remote.communication.tag;

import java.lang.reflect.Type;

import com.planetrealms.skyblock.planet.remote.communication.PlanetRequest;
import lombok.Getter;
import org.jetbrains.annotations.NotNullByDefault;

import java.util.UUID;

/**
 * Requests the hosting server to release the tag of an inactive planet.
 * The resulting tag change is published separately via PlanetSetPlanetTagNotification.
 */
@Getter
@NotNullByDefault
public class PlanetStealPlanetTagRequest extends PlanetRequest<Boolean> {
    // the planet which will now own the tag
    private final UUID otherPlanetId;

    public PlanetStealPlanetTagRequest(UUID planetId,
                                       UUID otherPlanetId) {
        super(planetId);
        this.otherPlanetId = otherPlanetId;
    }

    @Override
    public Type getResponseType() {
        return Boolean.class;
    }
}
