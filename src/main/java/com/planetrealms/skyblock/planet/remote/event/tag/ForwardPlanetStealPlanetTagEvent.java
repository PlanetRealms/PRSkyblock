package com.planetrealms.skyblock.planet.remote.event.tag;

import java.lang.reflect.Type;

import com.planetrealms.skyblock.planet.remote.event.ForwardPlanetEvent;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

/**
 * Requests the hosting server to release the tag of an inactive planet.
 * The resulting tag change is published separately via RemotePlanetSetPlanetTagEvent.
 */
@Getter
// FIXME create RPC and use it!
public class ForwardPlanetStealPlanetTagEvent extends ForwardPlanetEvent<Boolean> {
    // the planet which will now own the tag
    private final @NotNull UUID otherPlanetId;

    public ForwardPlanetStealPlanetTagEvent(@NotNull UUID planetId,
                                           @NotNull UUID otherPlanetId) {
        super(planetId);
        this.otherPlanetId = otherPlanetId;
    }
    @Override
    public Type getResponseType() {
        return Boolean.class;
    }
}
