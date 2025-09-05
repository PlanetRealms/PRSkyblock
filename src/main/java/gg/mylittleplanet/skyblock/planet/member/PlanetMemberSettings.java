package gg.mylittleplanet.skyblock.planet.member;

import gg.mylittleplanet.morphia.annotations.Entity;
import gg.mylittleplanet.skyblock.planet.member.settings.PlanetMemberSettingImpl;
import gg.mylittleplanet.skyblock.setttings.type.AbstractSetting;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.RequiredArgsConstructor;
import org.jetbrains.annotations.NotNull;

import java.util.HashMap;

@RequiredArgsConstructor
@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PUBLIC)
public class PlanetMemberSettings {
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
