package gg.mylittleplanet.skyblock.actions.context;

import gg.mylittleplanet.skyblock.planet.PlanetInstance;
import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetData;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;

@Getter
public class PlanetInstanceActionContext extends RemotePlanetActionContext {
    private final @NotNull PlanetInstance planetInstance;

    public PlanetInstanceActionContext(@NotNull MLPPlayer player, @NotNull PlanetInstance planetInstance) {
        super(player, RemotePlanetData.of(planetInstance));
        this.planetInstance = planetInstance;
    }
}
