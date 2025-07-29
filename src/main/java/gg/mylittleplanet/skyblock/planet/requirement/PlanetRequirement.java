package gg.mylittleplanet.skyblock.planet.requirement;

import gg.mylittleplanet.skyblock.planet.PlanetInstance;
import gg.mylittleplanet.skyblock.requirement.Requirement;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.jetbrains.annotations.NotNull;

@RequiredArgsConstructor
@Getter
public abstract class PlanetRequirement implements Requirement<PlanetInstance> {
    private final @NotNull String metDescription;
    private final @NotNull String notMetDescription;


}
