package com.planetrealms.skyblock.actions.context;

import com.planetrealms.skyblock.planet.PlanetInstance;
import com.planetrealms.skyblock.planet.remote.RemotePlanetData;
import com.planetrealms.skyblock.player.PRPlayer;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;

@Getter
public class PlanetInstanceActionContext extends RemotePlanetActionContext {
    private final @NotNull PlanetInstance planetInstance;

    public PlanetInstanceActionContext(@NotNull PRPlayer player, @NotNull PlanetInstance planetInstance) {
        super(player, RemotePlanetData.of(planetInstance));
        this.planetInstance = planetInstance;
    }
}
