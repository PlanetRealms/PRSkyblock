package gg.mylittleplanet.skyblock.planet.settings;

import gg.mylittleplanet.skyblock.planet.member.settings.PlanetMemberSettingImpl;
import gg.mylittleplanet.skyblock.planet.pvp.PlanetPVPMode;
import gg.mylittleplanet.skyblock.setttings.impl.BooleanSettings;
import gg.mylittleplanet.skyblock.setttings.impl.EnumSettings;
import gg.mylittleplanet.skyblock.setttings.type.AbstractSetting;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.function.Supplier;

@Getter
@RequiredArgsConstructor
public enum PlanetSettingImpl {
    PUBLIC_WARP(
            PlanetMemberSettingImpl.PLANET_SETTINGS_MANAGE,
            () -> new BooleanSettings(false)
    ),
    // FIXME this just disallows spread but does not stop fire from being started. Like lava spawning fire
    FIRE_SPREAD(
            PlanetMemberSettingImpl.PLANET_SETTINGS_MANAGE,
            () -> new BooleanSettings(false)
    ),
    PVP(
            PlanetMemberSettingImpl.PLANET_SETTINGS_MANAGE,
            () -> new EnumSettings<>(PlanetPVPMode.DISABLED, PlanetPVPMode.class)
    );

    private final @Nullable PlanetMemberSettingImpl memberPermission;
    private final @NotNull Supplier<@NotNull AbstractSetting<?>> defaultValueSupplier;
}