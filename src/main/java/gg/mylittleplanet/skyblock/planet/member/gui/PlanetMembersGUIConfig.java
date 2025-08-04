package gg.mylittleplanet.skyblock.planet.member.gui;

import gg.mylittleplanet.toolkit.builder.ConfigItemBuilder;
import org.jetbrains.annotations.NotNull;

import java.time.format.DateTimeFormatter;

public record PlanetMembersGUIConfig(
        @NotNull String title,
        @NotNull ConfigItemBuilder memberButton,
        @NotNull ConfigItemBuilder ownerButton,
        @NotNull DateTimeFormatter dateFormatter
) {
}
