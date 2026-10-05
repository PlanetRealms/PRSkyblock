package com.planetrealms.skyblock.papi;

import com.planetrealms.skyblock.PRSkyblock;
import com.planetrealms.toolkit.config.ConfigPropertyClass;
import com.planetrealms.toolkit.config.property.ConfigProperty;
import org.bukkit.configuration.ConfigurationSection;

import java.io.File;
import java.util.HashMap;
import java.util.Map;

public class PlaceholderTransformationsConfig extends ConfigPropertyClass {

    public PlaceholderTransformationsConfig() {
        super(PRSkyblock.INSTANCE, PRSkyblock.INSTANCE.getFileLoader().loadSingleFile(new File(PRSkyblock.INSTANCE.getDataFolder(), "placeholder_transformations.yml")));
    }

    public static final ConfigProperty<Map<String, Map<String, String>>> TRANSFORMATIONS = new ConfigProperty<>("placeholder-transformations", config -> {
        final Map<String, Map<String, String>> result = new HashMap<>();
        if (config == null) return result;

        for (String placeholderKey : config.getKeys(false)) {
            final ConfigurationSection section = config.getConfigurationSection(placeholderKey);
            if (section == null) continue;

            final Map<String, String> valueMap = new HashMap<>();
            for (String valKey : section.getKeys(false)) {
                final String transformedVal = section.getString(valKey);
                if (transformedVal != null) {
                    valueMap.put(valKey, transformedVal);
                }
            }
            result.put(placeholderKey.toLowerCase(), valueMap);
        }
        return result;
    });

    /**
     * Finds transformation for a given placeholder key and raw output value.
     * Returns null if no transformation is specified.
     */
    public static String getTransformation(String placeholderKey, String rawValue) {
        if (placeholderKey == null || rawValue == null) return null;
        final Map<String, Map<String, String>> map = TRANSFORMATIONS.get();
        if (map == null) return null;

        final Map<String, String> valueMap = map.get(placeholderKey.toLowerCase());
        if (valueMap == null) return null;

        return valueMap.get(rawValue);
    }
}
