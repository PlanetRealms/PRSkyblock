package com.planetrealms.skyblock.planet.event.player;

import com.planetrealms.skyblock.planet.PlanetInstance;
import com.planetrealms.skyblock.planet.event.PlanetEvent;
import com.planetrealms.skyblock.player.PRPlayer;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;

/**
 * This is a base class for events that involve a player on a planet.
 */
@Getter
public abstract class PlanetPlayerEvent extends PlanetEvent {
    private final @NotNull PRPlayer player;

    public PlanetPlayerEvent(@NotNull PlanetInstance planetInstance, @NotNull PRPlayer player) {
        super(planetInstance);
        this.player = player;
    }
}
