package com.planetrealms.skyblock.planet.remote.communication;

import com.planetrealms.skyblock.remote.communication.SkyblockForwardRequest;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

/**
 * Base class for events related to remote planets.
 * This class is used to represent events that occur on a remote planet.
 */
@RequiredArgsConstructor
@Getter
public abstract class PlanetRPCRequest<T> extends SkyblockForwardRequest<T> {
    private final @NotNull UUID planetId;
}
