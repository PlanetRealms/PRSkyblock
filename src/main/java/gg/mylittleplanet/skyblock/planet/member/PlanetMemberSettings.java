package gg.mylittleplanet.skyblock.planet.member;

import dev.morphia.annotations.Entity;
import dev.morphia.annotations.PostLoad;
import gg.mylittleplanet.skyblock.planet.member.settings.PlanetMemberSettingImpl;
import gg.mylittleplanet.skyblock.planet.remote.event.player.member.RemotePlanetPlayerChangedMemberSettingEvent;
import gg.mylittleplanet.skyblock.setttings.type.AbstractSetting;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.jetbrains.annotations.NotNull;

import java.util.HashMap;

@RequiredArgsConstructor
@Entity
@Getter
public class PlanetMemberSettings {
    private @NotNull HashMap<@NotNull String, @NotNull AbstractSetting<?>> settingsMap;

    @SuppressWarnings("unchecked")
    public <T> AbstractSetting<T> getSetting(@NotNull PlanetMemberSettingImpl settingImpl) {
        final AbstractSetting<T> setting = (AbstractSetting<T>) settingsMap.get(settingImpl.name());
        if (setting == null) {
            final AbstractSetting<T> newSetting = (AbstractSetting<T>) settingImpl.getDefaultValueSupplier().get();
            settingsMap.put(settingImpl.name(), newSetting);
            return newSetting;
        }

        return setting;
    }
}
