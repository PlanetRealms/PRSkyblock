package gg.mylittleplanet.skyblock.planet.event.player;

import gg.mylittleplanet.skyblock.planet.PlanetInstance;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;

/**
 * This event is called when a player enters a planet world. Can be any planet, not just the one he's a member of.
 */
@Getter
public class PlayerPlanetEnterEvent extends PlanetPlayerEvent {
    /**
     * Whether the player has already been in this world already and just teleported back to the planet home by doing /planet home or /planet warp {this_planet}.
     * If false, the player just entered the planet world from another world/server
     */
    private final boolean alreadyOnThePlanet;

    public PlayerPlanetEnterEvent(@NotNull PlanetInstance planetInstance, @NotNull MLPPlayer player, boolean alreadyOnThePlanet) {
        super(planetInstance, player);
        this.alreadyOnThePlanet = alreadyOnThePlanet;
    }
}
