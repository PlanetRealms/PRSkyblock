package com.planetrealms.skyblock.requirement.planet;

import com.planetrealms.skyblock.planet.PlanetInstance;
import com.planetrealms.skyblock.planet.remote.RemotePlanetData;
import com.planetrealms.skyblock.requirement.RequirementContext;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.jetbrains.annotations.NotNull;

@Getter
public class PlanetInstanceRequirementContext extends RemotePlanetRequirementContext {
    private final @NotNull PlanetInstance planetInstance;

    public PlanetInstanceRequirementContext(@NotNull PlanetInstance planetInstance) {
        super(RemotePlanetData.of(planetInstance));
        this.planetInstance = planetInstance;
    }
}
