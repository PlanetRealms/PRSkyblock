package com.planetrealms.skyblock.planet.settings.event;

import com.planetrealms.skyblock.planet.PlanetInstance;
import com.planetrealms.skyblock.planet.event.PlanetEvent;
import com.planetrealms.skyblock.planet.settings.PlanetSettingImpl;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;

@Getter
public class PlanetSettingChangeEvent extends PlanetEvent {
    private final @NotNull PlanetSettingImpl settingImpl;

    public PlanetSettingChangeEvent(@NotNull PlanetInstance planetInstance, @NotNull PlanetSettingImpl settingImpl) {
        super(planetInstance);
        this.settingImpl = settingImpl;
    }
}
