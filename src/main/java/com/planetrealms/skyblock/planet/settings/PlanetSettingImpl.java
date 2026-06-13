package com.planetrealms.skyblock.planet.settings;

import com.planetrealms.skyblock.planet.member.settings.PlanetMemberSettingImpl;
import com.planetrealms.skyblock.planet.pvp.PlanetPVPMode;
import com.planetrealms.skyblock.setttings.impl.BooleanSettings;
import com.planetrealms.skyblock.setttings.impl.EnumSettings;
import com.planetrealms.skyblock.setttings.type.AbstractSetting;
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