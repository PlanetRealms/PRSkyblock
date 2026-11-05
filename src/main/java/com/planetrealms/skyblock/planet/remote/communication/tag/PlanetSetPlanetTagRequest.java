package com.planetrealms.skyblock.planet.remote.communication.tag;

import com.planetrealms.skyblock.planet.remote.communication.PlanetRPCRequest;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.lang.reflect.Type;
import java.util.UUID;

/**
 * Asks the planet host to set or remove the planet tag.
 */
@Getter
public class PlanetSetPlanetTagRequest extends PlanetRPCRequest<Boolean> {
    private final @Nullable String tag;

    public PlanetSetPlanetTagRequest(@NotNull UUID planetId, @Nullable String tag) {
        super(planetId);
        this.tag = tag;
    }

    @Override
    public @NotNull Type getResponseType() {
        return Boolean.class;
    }
}
