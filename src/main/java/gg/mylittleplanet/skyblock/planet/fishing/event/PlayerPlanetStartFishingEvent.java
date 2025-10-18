package gg.mylittleplanet.skyblock.planet.fishing.event;

import gg.mylittleplanet.skyblock.planet.PlanetInstance;
import gg.mylittleplanet.skyblock.planet.event.player.PlanetPlayerEvent;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import lombok.Getter;
import lombok.Setter;
import org.bukkit.event.Cancellable;
import org.jetbrains.annotations.NotNull;

/**
 * Called when a player breaks a block in a planet.
 */
@Getter
@Setter
public class PlayerPlanetStartFishingEvent extends PlanetPlayerEvent implements Cancellable {
    private boolean cancelled = false;

    public PlayerPlanetStartFishingEvent(@NotNull PlanetInstance planetInstance,
                                         @NotNull MLPPlayer player) {
        super(planetInstance, player);
    }
}
