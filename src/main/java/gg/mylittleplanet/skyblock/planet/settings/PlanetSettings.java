package gg.mylittleplanet.skyblock.planet.settings;

import gg.mylittleplanet.morphia.annotations.Entity;
import gg.mylittleplanet.skyblock.planet.PlanetInstance;
import gg.mylittleplanet.skyblock.planet.settings.event.PlanetSettingChangeEvent;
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
public class PlanetSettings {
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
    }

    public void setNextValueAndCallEvent(@NotNull PlanetInstance planetInstance,
                                         @NotNull PlanetSettingImpl settingImpl,
                                         @NotNull AbstractSetting<?> setting) {
        setting.setNextValue();
        new PlanetSettingChangeEvent(planetInstance, settingImpl).callEvent();
    }

    // FIXME finish. Or is it finished already?? CHECK - MAKE SURE
    public void setPreviousValueAndCallEvent(@NotNull PlanetInstance planetInstance,
                                         @NotNull PlanetSettingImpl settingImpl,
                                         @NotNull AbstractSetting<?> setting) {
        setting.setPreviousValue();
        new PlanetSettingChangeEvent(planetInstance, settingImpl).callEvent();
    }
}