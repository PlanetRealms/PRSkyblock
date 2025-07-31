package gg.mylittleplanet.skyblock.planet.settings;

import gg.mylittleplanet.skyblock.setttings.impl.BooleanSettings;
import gg.mylittleplanet.skyblock.setttings.type.AbstractSetting;
import gg.mylittleplanet.skyblock.setttings.type.AbstractSettingImpl;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.jetbrains.annotations.NotNull;

import java.util.function.Supplier;

@Getter
@RequiredArgsConstructor
public enum PlanetSettingImpl {
    PUBLIC_HOME(AbstractSettingImpl.BOOLEAN, () -> new BooleanSettings(true));

    private final @NotNull AbstractSettingImpl settingType;
    private final @NotNull Supplier<AbstractSetting<?>> defaultValueSupplier;
}