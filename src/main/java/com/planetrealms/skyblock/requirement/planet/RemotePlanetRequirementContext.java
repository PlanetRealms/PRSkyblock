package com.planetrealms.skyblock.requirement.planet;

import com.planetrealms.skyblock.planet.remote.RemotePlanetData;
import com.planetrealms.skyblock.requirement.RequirementContext;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.jetbrains.annotations.NotNull;

@Getter
@RequiredArgsConstructor
public class RemotePlanetRequirementContext implements RequirementContext {
    private final @NotNull RemotePlanetData remotePlanetData;
}
