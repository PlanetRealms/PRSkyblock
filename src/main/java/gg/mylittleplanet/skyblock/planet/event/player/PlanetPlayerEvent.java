package gg.mylittleplanet.skyblock.planet.event.player;

import gg.mylittleplanet.skyblock.planet.PlanetInstance;
import gg.mylittleplanet.skyblock.planet.event.PlanetEvent;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;

/**
 * This is a base class for events that involve a player on a planet.
 */
@Getter
public abstract class PlanetPlayerEvent extends PlanetEvent {
    private final @NotNull MLPPlayer player;

    public PlanetPlayerEvent(@NotNull PlanetInstance planetInstance, @NotNull MLPPlayer player) {
        super(planetInstance);
        this.player = player;
    }
}
