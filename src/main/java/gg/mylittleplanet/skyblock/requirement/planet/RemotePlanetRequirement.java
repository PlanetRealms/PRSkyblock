package gg.mylittleplanet.skyblock.requirement.planet;

import gg.mylittleplanet.skyblock.requirement.ActionRequirement;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.jetbrains.annotations.NotNull;

import java.util.List;

@RequiredArgsConstructor
@Getter
public abstract class RemotePlanetRequirement implements ActionRequirement<RemotePlanetRequirementContext> {
    private final @NotNull String metDescription;
    private final @NotNull String notMetDescription;
    private final @NotNull List<@NotNull String> notMetActions;
}
