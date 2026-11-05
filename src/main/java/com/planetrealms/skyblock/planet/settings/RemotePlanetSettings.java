package com.planetrealms.skyblock.planet.settings;

import com.planetrealms.skyblock.setttings.type.AbstractSetting;
import com.planetrealms.skyblock.setttings.type.ImmutableSettingView;
import com.planetrealms.skyblock.setttings.type.SettingValues;
import com.planetrealms.skyblock.setttings.type.SettingView;
import org.jetbrains.annotations.NotNullByDefault;
import org.jetbrains.annotations.Unmodifiable;

import java.util.EnumMap;
import java.util.Map;

/**
 * Immutable, wire-safe snapshot of a planet's settings.
 * Only string values are serialized; no mutable AbstractSetting is shared.
 */
@NotNullByDefault
public record RemotePlanetSettings(
        @Unmodifiable Map<PlanetSettingImpl, String> values
) implements PlanetSettingsView {

    public RemotePlanetSettings {
        values = Map.copyOf(values);
    }

    public static RemotePlanetSettings of(PlanetSettings settings) {
        final Map<PlanetSettingImpl, String> snapshot = new EnumMap<>(PlanetSettingImpl.class);
        for (PlanetSettingImpl setting : PlanetSettingImpl.values())
            snapshot.put(setting, settings.getSetting(setting).getStringRepresentation());
        return new RemotePlanetSettings(snapshot);
    }

    @Override
    @SuppressWarnings("unchecked")
    public <T> SettingView<T> getSetting(PlanetSettingImpl settingImpl) {
        final AbstractSetting<T> defaultSetting =
                (AbstractSetting<T>) settingImpl.getDefaultValueSupplier().get();
        final String savedValue = values.get(settingImpl);
        if (savedValue != null)
            defaultSetting.setValue((T) SettingValues.parse(defaultSetting, savedValue));
        return ImmutableSettingView.of(defaultSetting);
    }
}
