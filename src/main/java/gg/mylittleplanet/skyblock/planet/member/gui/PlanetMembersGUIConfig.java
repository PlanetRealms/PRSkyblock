package gg.mylittleplanet.skyblock.planet.member.gui;

import gg.mylittleplanet.toolkit.builder.ConfigItemBuilder;
import org.jetbrains.annotations.NotNull;

public record PlanetMembersGUIConfig(
        @NotNull String title,
        @NotNull ConfigItemBuilder memberButton
) {
}
