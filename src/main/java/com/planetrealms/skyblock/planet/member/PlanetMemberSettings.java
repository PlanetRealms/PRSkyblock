package com.planetrealms.skyblock.planet.member;

import com.planetrealms.morphia.annotations.Entity;
import com.planetrealms.skyblock.planet.member.settings.PlanetMemberSettingImpl;
import com.planetrealms.skyblock.setttings.type.AbstractSetting;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import lombok.RequiredArgsConstructor;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Unmodifiable;

import java.util.EnumMap;
import java.util.HashMap;
import java.util.Map;

@RequiredArgsConstructor
@Entity
@NoArgsConstructor(access = AccessLevel.PUBLIC)
public class PlanetMemberSettings implements PlanetMemberSettingsView {
    private @NotNull HashMap<@NotNull PlanetMemberSettingImpl, @NotNull AbstractSetting<?>> settingsMap;

    /**
     * Copy persisted permission values without populating absent defaults.
     * Remote views resolve those defaults when read.
     */
    @Unmodifiable
    public Map<PlanetMemberSettingImpl, String> snapshotValues() {
        final Map<PlanetMemberSettingImpl, String> snapshot = new EnumMap<>(PlanetMemberSettingImpl.class);
        settingsMap.forEach((key, value) -> snapshot.put(key, value.getStringRepresentation()));
        return Map.copyOf(snapshot);
    }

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
