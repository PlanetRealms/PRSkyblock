package gg.mylittleplanet.skyblock.planet.settings;

import gg.mylittleplanet.skyblock.planet.member.settings.PlanetMemberSettingImpl;
import gg.mylittleplanet.skyblock.setttings.impl.BooleanSettings;
import gg.mylittleplanet.skyblock.setttings.type.AbstractSetting;
import gg.mylittleplanet.skyblock.setttings.type.AbstractSettingImpl;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.function.Supplier;

@Getter
@RequiredArgsConstructor
public enum PlanetSettingImpl {
    PUBLIC_HOME(
            AbstractSettingImpl.BOOLEAN,
            PlanetMemberSettingImpl.PLANET_WARP_VISIBILITY_TOGGLE,
            () -> new BooleanSettings(true)
    );

    private final @NotNull AbstractSettingImpl settingType;
    private final @Nullable PlanetMemberSettingImpl memberPermission;
    private final @NotNull Supplier<AbstractSetting<?>> defaultValueSupplier;
}