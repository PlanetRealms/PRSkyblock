package com.planetrealms.skyblock.planet.member.event;

import com.planetrealms.skyblock.planet.PlanetInstance;
import com.planetrealms.skyblock.planet.event.PlanetEvent;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

/**
 * This is the base class for all planet member-related events.
 */
@Getter
public abstract class PlanetMemberEvent extends PlanetEvent {
    private final @NotNull UUID playerId;

    public PlanetMemberEvent(@NotNull PlanetInstance instance, @NotNull UUID playerId) {
        super(instance);
        this.playerId = playerId;
    }
}
