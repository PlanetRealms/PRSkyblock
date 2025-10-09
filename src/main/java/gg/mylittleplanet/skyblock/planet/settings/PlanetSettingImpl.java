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
            PlanetMemberSettingImpl.PLANET_WARP_VISIBILITY_TOGGLE,
            () -> new BooleanSettings(true)
    ),
    // FIXME implement
    FIRE_SPREAD(
            // FIXME?
            null,
            () -> new BooleanSettings(true)
    ),
    // FIXME implement
    PVP(
            // FIXME?
            null,
            () -> new EnumSettings<>(PlanetPVPMode.DISABLED, PlanetPVPMode.class)
    );

    private final @Nullable PlanetMemberSettingImpl memberPermission;
    private final @NotNull Supplier<AbstractSetting<?>> defaultValueSupplier;
}