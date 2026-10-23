package com.planetrealms.skyblock.planet.member.gui;

import com.planetrealms.skyblock.gui.GUIConfig;
import lombok.Getter;
import org.jetbrains.annotations.NotNullByDefault;

import java.time.format.DateTimeFormatter;
import java.util.Map;

@Getter
@NotNullByDefault
public final class PlanetMembersGUIConfig extends GUIConfig {
    private final DateTimeFormatter dateFormat;

    public PlanetMembersGUIConfig(String title,
                                  String[] pattern,
                                  Map<Character, GUIConfig.ButtonMapping> buttonMappings,
                                  Map<String, GUIButton> items,
                                  DateTimeFormatter dateFormat) {
        super(title, pattern, buttonMappings, items);
        this.dateFormat = dateFormat;
    }
}
