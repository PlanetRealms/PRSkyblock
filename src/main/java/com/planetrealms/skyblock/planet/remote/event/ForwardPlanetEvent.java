package com.planetrealms.skyblock.planet.remote.event;

import com.planetrealms.skyblock.remote.event.ForwardEvent;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

/**
 * A one-way action request for a planet on another server.
 */
@Getter
@RequiredArgsConstructor
public abstract class ForwardPlanetEvent<T> extends ForwardEvent<T> {
    private final @NotNull UUID planetId;
}
