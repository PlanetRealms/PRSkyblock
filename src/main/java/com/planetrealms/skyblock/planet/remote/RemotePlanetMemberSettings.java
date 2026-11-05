package com.planetrealms.skyblock.planet.remote;

import com.planetrealms.skyblock.planet.member.PlanetMemberSettings;
import com.planetrealms.skyblock.planet.member.settings.PlanetMemberSettingImpl;
import org.jetbrains.annotations.NotNull;

import java.util.Map;
import java.util.stream.Collectors;

/** Immutable boolean member permissions; missing values use defaults without modifying the map. */
public record RemotePlanetMemberSettings(Map<PlanetMemberSettingImpl, Boolean> values) {
    public RemotePlanetMemberSettings {
        values = Map.copyOf(values);
    }

    public static @NotNull RemotePlanetMemberSettings of(@NotNull PlanetMemberSettings settings) {
        return new RemotePlanetMemberSettings(settings.getSettingsMap().entrySet().stream()
                .collect(Collectors.toUnmodifiableMap(
                        Map.Entry::getKey,
                        entry -> Boolean.TRUE.equals(entry.getValue().getValue())
                )));
    }

    public boolean getValue(@NotNull PlanetMemberSettingImpl setting) {
        return values.getOrDefault(setting, false);
    }

    public @NotNull String getValueString(@NotNull PlanetMemberSettingImpl setting) {
        return Boolean.toString(getValue(setting));
    }
}
