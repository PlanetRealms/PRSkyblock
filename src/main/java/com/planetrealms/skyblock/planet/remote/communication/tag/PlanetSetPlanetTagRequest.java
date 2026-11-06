package com.planetrealms.skyblock.planet.remote.communication.tag;

import com.planetrealms.skyblock.planet.remote.communication.PlanetRequest;
import lombok.Getter;
import org.jetbrains.annotations.NotNullByDefault;
import org.jetbrains.annotations.Nullable;

import java.lang.reflect.Type;
import java.util.UUID;

/**
 * Asks the planet host to set or remove the planet tag.
 */
@Getter
@NotNullByDefault
public class PlanetSetPlanetTagRequest extends PlanetRequest<Boolean> {
    private final @Nullable String tag;

    public PlanetSetPlanetTagRequest(UUID planetId, @Nullable String tag) {
        super(planetId);
        this.tag = tag;
    }

    @Override
    public Type getResponseType() {
        return Boolean.class;
    }
}
