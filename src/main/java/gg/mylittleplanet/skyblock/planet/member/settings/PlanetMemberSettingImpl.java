package gg.mylittleplanet.skyblock.planet.member.settings;

import gg.mylittleplanet.skyblock.setttings.impl.BooleanSettings;
import gg.mylittleplanet.skyblock.setttings.type.AbstractSetting;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.jetbrains.annotations.NotNull;

import java.util.function.Supplier;

@Getter
@RequiredArgsConstructor
public enum PlanetMemberSettingImpl {
    KICK_MEMBERS(() -> new BooleanSettings(false)),
    INVITE_MEMBERS(() -> new BooleanSettings(false)),
    ACCESS_PLANET_BANK(() -> new BooleanSettings(false)),
    PLANET_SETTINGS_MANAGE(() -> new BooleanSettings(false)),
    PLANET_TAG_MANAGE(() -> new BooleanSettings(false)),
    PLANET_WARP_LOCATION_SET(() -> new BooleanSettings(false)),
    BREAK_BLOCKS(() -> new BooleanSettings(false)),
    PLACE_BLOCKS(() -> new BooleanSettings(false)),
    OPEN_CHEST(() -> new BooleanSettings(false)),
    PLACE_AND_COLLECT_PET_EGGS(() -> new BooleanSettings(false)),
    PLACE_AND_BREAK_SPAWNERS(() -> new BooleanSettings(false)),
    MANAGE_PERMISSIONS(() -> new BooleanSettings(false)),
    PLANET_BIN(() -> new BooleanSettings(false));

    private final @NotNull Supplier<AbstractSetting<?>> defaultValueSupplier;
}