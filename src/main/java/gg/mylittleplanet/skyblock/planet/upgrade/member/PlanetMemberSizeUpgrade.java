package gg.mylittleplanet.skyblock.planet.upgrade.member;

import gg.mylittleplanet.skyblock.requirement.ActionRequirement;
import gg.mylittleplanet.toolkit.builder.ConfigItemBuilder;
import org.jetbrains.annotations.NotNull;

import java.util.List;

public record PlanetMemberSizeUpgrade(int planetMemberSizeLimit,
                                      @NotNull ConfigItemBuilder itemBuilder,
                                      @NotNull List<@NotNull ActionRequirement> requirements,
                                      @NotNull List<@NotNull String> actionsForInitiator,
                                      @NotNull List<@NotNull String> actionsForMembers
) {
}
