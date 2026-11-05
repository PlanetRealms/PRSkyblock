package com.planetrealms.skyblock.planet.remote.communication;

import com.planetrealms.skyblock.remote.communication.SkyblockForwardRequest;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

/**
 * A one-way action request for a planet on another server.
 */
@Getter
@RequiredArgsConstructor
public abstract class PlanetRequest<T> extends SkyblockForwardRequest<T> {
    private final @NotNull UUID planetId;
}
