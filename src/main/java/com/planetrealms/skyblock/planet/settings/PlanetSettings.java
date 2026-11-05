package com.planetrealms.skyblock.planet.settings;

import com.planetrealms.morphia.annotations.Entity;
import com.planetrealms.skyblock.planet.PlanetInstance;
import com.planetrealms.skyblock.planet.settings.event.PlanetSettingChangeEvent;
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
public class PlanetSettings implements PlanetSettingsView {
    private @NotNull HashMap<@NotNull PlanetSettingImpl, @NotNull AbstractSetting<?>> settingsMap;

    @SuppressWarnings("unchecked")
    public <T> @NotNull AbstractSetting<T> getSetting(@NotNull PlanetSettingImpl settingImpl) {
        final AbstractSetting<T> setting = (AbstractSetting<T>) settingsMap.get(settingImpl);
        if (setting == null) {
            final AbstractSetting<T> newSetting = (AbstractSetting<T>) settingImpl.getDefaultValueSupplier().get();
            settingsMap.put(settingImpl, newSetting);
            return newSetting;
        }

        return setting;
    }

    public void setValueAndCallEvent(@NotNull PlanetInstance planetInstance,
                                     @NotNull PlanetSettingImpl settingImpl,
                                     @NotNull AbstractSetting setting,
                                     @NotNull Object value) {
        setting.setValue(value);
        new PlanetSettingChangeEvent(planetInstance, settingImpl).callEvent();
        planetInstance.getPlanetData().postRemoteChange();
    }

    public void setNextValueAndCallEvent(@NotNull PlanetInstance planetInstance,
                                         @NotNull PlanetSettingImpl settingImpl,
                                         @NotNull AbstractSetting<?> setting) {
        setting.setNextValue();
        new PlanetSettingChangeEvent(planetInstance, settingImpl).callEvent();
        planetInstance.getPlanetData().postRemoteChange();
    }

    public void setPreviousValueAndCallEvent(@NotNull PlanetInstance planetInstance,
                                         @NotNull PlanetSettingImpl settingImpl,
                                         @NotNull AbstractSetting<?> setting) {
        setting.setPreviousValue();
        new PlanetSettingChangeEvent(planetInstance, settingImpl).callEvent();
        planetInstance.getPlanetData().postRemoteChange();
    }
}