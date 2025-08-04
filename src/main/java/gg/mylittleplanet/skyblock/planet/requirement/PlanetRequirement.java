package gg.mylittleplanet.skyblock.planet.requirement;

import gg.mylittleplanet.skyblock.planet.PlanetInstance;
import gg.mylittleplanet.skyblock.requirement.ActionRequirement;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.jetbrains.annotations.NotNull;

import java.util.List;

@RequiredArgsConstructor
@Getter
public abstract class PlanetRequirement implements ActionRequirement<PlanetInstance> {
    private final @NotNull String metDescription;
    private final @NotNull String notMetDescription;
    private final @NotNull List<@NotNull String> notMetActions;
}
