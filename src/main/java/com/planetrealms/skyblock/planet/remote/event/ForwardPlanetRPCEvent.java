package com.planetrealms.skyblock.planet.remote.event;

import com.planetrealms.toolkit.message_queue.RemoteRPCEvent;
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
public abstract class ForwardPlanetRPCEvent<T> extends RemoteRPCEvent<T> {
    private final @NotNull UUID planetId;
}
