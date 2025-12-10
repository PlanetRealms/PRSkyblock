package gg.mylittleplanet.skyblock.requirement.planet;

import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetData;
import gg.mylittleplanet.skyblock.requirement.RequirementContext;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.jetbrains.annotations.NotNull;

@Getter
@RequiredArgsConstructor
public class RemotePlanetRequirementContext implements RequirementContext {
    private final @NotNull RemotePlanetData remotePlanetData;
}
