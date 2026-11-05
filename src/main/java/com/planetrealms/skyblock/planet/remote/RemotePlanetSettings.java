package com.planetrealms.skyblock.planet.remote;

import com.planetrealms.skyblock.planet.settings.PlanetSettingImpl;
import com.planetrealms.skyblock.planet.settings.PlanetSettings;
import com.planetrealms.skyblock.setttings.impl.BooleanSettings;
import com.planetrealms.skyblock.setttings.impl.EnumSettings;
import com.planetrealms.skyblock.setttings.type.AbstractSetting;
import org.jetbrains.annotations.NotNull;

import java.util.Map;
import java.util.stream.Collectors;

/**
 * Detached, immutable settings snapshot. Only string values are serialized;
 * mutable AbstractSetting objects never escape the owning planet.
 */
public record RemotePlanetSettings(Map<PlanetSettingImpl, String> values) {
    public RemotePlanetSettings {
        values = Map.copyOf(values);
    }

    public static @NotNull RemotePlanetSettings of(@NotNull PlanetSettings settings) {
        return new RemotePlanetSettings(settings.getSettingsMap().entrySet().stream()
                .collect(Collectors.toUnmodifiableMap(
                        Map.Entry::getKey,
                        entry -> entry.getValue().getStringRepresentation()
                )));
    }

    public @NotNull String getValueString(@NotNull PlanetSettingImpl key) {
        return values.getOrDefault(key, key.getDefaultValueSupplier().get().getStringRepresentation());
    }

    /** Only immutable Boolean or Enum objects are returned. */
    public @NotNull Object getValue(@NotNull PlanetSettingImpl key) {
        final AbstractSetting<?> prototype = key.getDefaultValueSupplier().get();
        final String raw = getValueString(key);
        if (prototype instanceof BooleanSettings) {
            if (!"true".equalsIgnoreCase(raw) && !"false".equalsIgnoreCase(raw))
                throw new IllegalArgumentException("Invalid boolean setting " + key + ": " + raw);
            return Boolean.parseBoolean(raw);
        }
        if (prototype instanceof EnumSettings<?> enumSetting) {
            for (Enum<?> option : enumSetting.getEnumClass().getEnumConstants())
                if (option.toString().equals(raw))
                    return option;
        }
        throw new IllegalArgumentException("Unsupported planet setting " + key + ": " + raw);
    }

    public @NotNull String getNextValueString(@NotNull PlanetSettingImpl key) {
        return adjacentValue(key, true);
    }

    public @NotNull String getPreviousValueString(@NotNull PlanetSettingImpl key) {
        return adjacentValue(key, false);
    }

    private String adjacentValue(PlanetSettingImpl key, boolean next) {
        final Object current = getValue(key);
        if (current instanceof Boolean bool)
            return Boolean.toString(!bool);
        if (current instanceof Enum<?> option) {
            final Enum<?>[] options = option.getDeclaringClass().getEnumConstants();
            return options[(option.ordinal() + (next ? 1 : options.length - 1)) % options.length].toString();
        }
        throw new IllegalArgumentException("Unsupported planet setting " + key);
    }
}
