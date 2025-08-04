package gg.mylittleplanet.skyblock.planet.member.settings;

import gg.mylittleplanet.skyblock.setttings.impl.BooleanSettings;
import gg.mylittleplanet.skyblock.setttings.type.AbstractSetting;
import gg.mylittleplanet.skyblock.setttings.type.AbstractSettingImpl;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.jetbrains.annotations.NotNull;

import java.util.function.Supplier;

@Getter
@RequiredArgsConstructor
public enum PlanetMemberSettingImpl {
    KICK_MEMBERS(AbstractSettingImpl.BOOLEAN, () -> new BooleanSettings(false)),
    INVITE_MEMBERS(AbstractSettingImpl.BOOLEAN, () -> new BooleanSettings(false)),
    // FIXME actually implement the settings
    ACCESS_PLANET_BANK(AbstractSettingImpl.BOOLEAN, () -> new BooleanSettings(false)),
    PLANET_WARP_VISIBILITY_TOGGLE(AbstractSettingImpl.BOOLEAN, () -> new BooleanSettings(false)),
    PLANET_WARP_LOCATION_SET(AbstractSettingImpl.BOOLEAN, () -> new BooleanSettings(false)),
    BREAK_BLOCKS(AbstractSettingImpl.BOOLEAN, () -> new BooleanSettings(false)),
    PLACE_BLOCKS(AbstractSettingImpl.BOOLEAN, () -> new BooleanSettings(false)),
    OPEN_CHEST(AbstractSettingImpl.BOOLEAN, () -> new BooleanSettings(false)),
    // FIXME actually implement the settings
    PLACE_AND_COLLECT_PET_EGGS(AbstractSettingImpl.BOOLEAN, () -> new BooleanSettings(false)),
    // FIXME actually implement the settings
    PLACE_AND_BREAK_SPAWNERS(AbstractSettingImpl.BOOLEAN, () -> new BooleanSettings(false)),
    MANAGE_PERMISSIONS(AbstractSettingImpl.BOOLEAN, () -> new BooleanSettings(false));

    private final @NotNull AbstractSettingImpl settingType;
    private final @NotNull Supplier<AbstractSetting<?>> defaultValueSupplier;
}