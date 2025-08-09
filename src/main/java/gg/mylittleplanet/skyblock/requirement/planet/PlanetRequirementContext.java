package gg.mylittleplanet.skyblock.requirement.planet;

import gg.mylittleplanet.skyblock.planet.PlanetInstance;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.requirement.player.PlayerRequirementContext;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;

@Getter
public class PlanetRequirementContext extends PlayerRequirementContext {
    private final @NotNull PlanetInstance planetInstance;

    public PlanetRequirementContext(@NotNull MLPPlayer player, @NotNull PlanetInstance planetInstance) {
        super(player);
        this.planetInstance = planetInstance;
    }
}
