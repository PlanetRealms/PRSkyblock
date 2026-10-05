package com.planetrealms.skyblock.papi;

import com.planetrealms.skyblock.PRSkyblock;
import com.planetrealms.toolkit.config.ConfigPropertyClass;
import com.planetrealms.toolkit.config.property.ConfigProperty;
import org.bukkit.configuration.ConfigurationSection;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.io.File;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

/**
 * Configuration class for managing placeholder output transformations.
 * Loads mappings defined in {@code placeholder_transformations.yml}.
 */
public class PlaceholderTransformationsConfig extends ConfigPropertyClass {

    public PlaceholderTransformationsConfig() {
        super(PRSkyblock.INSTANCE, PRSkyblock.INSTANCE.getFileLoader().loadSingleFile(new File(PRSkyblock.INSTANCE.getDataFolder(), "placeholder_transformations.yml")));
    }

    /**
     * Map of placeholder keys to value-replacement maps loaded from YAML configuration.
     * <p>
     * Example structure:
     * <pre>
     * placeholder-transformations:
     *   planet_level:
     *     "1": "I"
     *     "2": "?"
     * </pre>
     */
    public static final ConfigProperty<Map<String, Map<String, String>>> TRANSFORMATIONS = new ConfigProperty<>("placeholder-transformations", config -> {
        final Map<String, Map<String, String>> result = new HashMap<>();
        final var configSec = config.getConfigurationSection("placeholder-transformations");

        for (String placeholderKey : configSec.getKeys(false)) {
            final ConfigurationSection section = configSec.getConfigurationSection(placeholderKey);
            if (section == null) continue;

            final Map<String, String> valueMap = new HashMap<>();
            for (String valKey : section.getKeys(false)) {
                final String transformedVal = section.getString(valKey);
                if (transformedVal != null)
                    valueMap.put(valKey, transformedVal);
            }
            result.put(placeholderKey.toLowerCase(), Collections.unmodifiableMap(valueMap));
        }
        return Collections.unmodifiableMap(result);
    });

    /**
     * Finds the configured transformation for a given placeholder key and raw output value.
     *
     * @param placeholderKey The target placeholder key (e.g. "planet_level")
     * @param rawValue       The evaluated raw string output of the placeholder (e.g. "2")
     * @return The configured transformed string value, or {@code null} if no replacement exists.
     */
    public static @Nullable String getTransformation(@NotNull String placeholderKey, @Nullable String rawValue) {
        if (rawValue == null) return null;

        final Map<String, Map<String, String>> map = TRANSFORMATIONS.get();
        final Map<String, String> valueMap = map.get(placeholderKey.toLowerCase());
        if (valueMap == null) return null;

        return valueMap.get(rawValue);
    }
}
