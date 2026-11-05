package com.planetrealms.skyblock.planet.member;

import com.planetrealms.morphia.annotations.Entity;
import com.planetrealms.skyblock.planet.member.settings.PlanetMemberSettingImpl;
import com.planetrealms.skyblock.setttings.type.AbstractSetting;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.RequiredArgsConstructor;
import org.jetbrains.annotations.NotNull;

import java.util.HashMap;

@RequiredArgsConstructor
@Entity
@NoArgsConstructor(access = AccessLevel.PUBLIC)
public class PlanetMemberSettings implements PlanetMemberSettingsView {
    private @NotNull HashMap<@NotNull PlanetMemberSettingImpl, @NotNull AbstractSetting<?>> settingsMap;

    @SuppressWarnings("unchecked")
    public <T> @NotNull AbstractSetting<T> getSetting(@NotNull PlanetMemberSettingImpl settingImpl) {
        final AbstractSetting<T> setting = (AbstractSetting<T>) settingsMap.get(settingImpl);
        if (setting == null) {
            final AbstractSetting<T> newSetting = (AbstractSetting<T>) settingImpl.getDefaultValueSupplier().get();
            settingsMap.put(settingImpl, newSetting);
            return newSetting;
        }

        return setting;
    }
}
