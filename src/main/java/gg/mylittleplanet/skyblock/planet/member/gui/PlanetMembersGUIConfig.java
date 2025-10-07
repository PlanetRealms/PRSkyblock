package gg.mylittleplanet.skyblock.planet.member.gui;

import gg.mylittleplanet.skyblock.gui.GUIConfig;
import gg.mylittleplanet.toolkit.builder.ConfigItemBuilder;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;

import java.time.format.DateTimeFormatter;
import java.util.Map;

@Getter
public final class PlanetMembersGUIConfig extends GUIConfig {
    private final @NotNull DateTimeFormatter dateFormat;

    public PlanetMembersGUIConfig(@NotNull String title,
                                  @NotNull String @NotNull [] pattern,
                                  @NotNull Map<@NotNull Character, @NotNull ConfigItemBuilder> buttonMappings,
                                  @NotNull Map<@NotNull String, @NotNull GUIButton> items,
                                  @NotNull DateTimeFormatter dateFormat) {
        super(title, pattern, buttonMappings, items);
        this.dateFormat = dateFormat;
    }
}
