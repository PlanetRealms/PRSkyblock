package gg.mylittleplanet.skyblock.planet.settings;

import gg.mylittleplanet.skyblock.setttings.type.AbstractSettingImpl;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.jetbrains.annotations.NotNull;

@Getter
@RequiredArgsConstructor
public enum PlanetSettingImpl {
    PUBLIC_HOME(AbstractSettingImpl.BOOLEAN);

    private final @NotNull AbstractSettingImpl settingType;
}