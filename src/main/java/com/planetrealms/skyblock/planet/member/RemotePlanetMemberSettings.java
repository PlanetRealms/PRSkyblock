package com.planetrealms.skyblock.planet.member;

import com.planetrealms.skyblock.planet.member.settings.PlanetMemberSettingImpl;
import com.planetrealms.skyblock.setttings.type.AbstractSetting;
import com.planetrealms.skyblock.setttings.type.ImmutableSettingView;
import com.planetrealms.skyblock.setttings.type.SettingValues;
import com.planetrealms.skyblock.setttings.type.SettingView;
import org.jetbrains.annotations.NotNullByDefault;
import org.jetbrains.annotations.Unmodifiable;

import java.util.EnumMap;
import java.util.Map;

/** Immutable and detached member-permission snapshot for remote planet data. */
@NotNullByDefault
public record RemotePlanetMemberSettings(
        @Unmodifiable Map<PlanetMemberSettingImpl, String> values
) implements PlanetMemberSettingsView {

    public RemotePlanetMemberSettings {
        values = Map.copyOf(values);
    }

    public static RemotePlanetMemberSettings of(PlanetMemberSettings settings) {
        final Map<PlanetMemberSettingImpl, String> snapshot = new EnumMap<>(PlanetMemberSettingImpl.class);
        for (PlanetMemberSettingImpl setting : PlanetMemberSettingImpl.values())
            snapshot.put(setting, settings.getSetting(setting).getStringRepresentation());
        return new RemotePlanetMemberSettings(snapshot);
    }

    @Override
    @SuppressWarnings("unchecked")
    public <T> SettingView<T> getSetting(PlanetMemberSettingImpl settingImpl) {
        final AbstractSetting<T> defaultSetting =
                (AbstractSetting<T>) settingImpl.getDefaultValueSupplier().get();
        final String savedValue = values.get(settingImpl);
        if (savedValue != null)
            defaultSetting.setValue((T) SettingValues.parse(defaultSetting, savedValue));
        return ImmutableSettingView.of(defaultSetting);
    }
}
