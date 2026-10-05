package com.planetrealms.skyblock.papi;

import com.planetrealms.skyblock.PRSkyblock;
import com.planetrealms.toolkit.config.ConfigPropertyClass;
import com.planetrealms.toolkit.config.property.ConfigProperty;
import org.bukkit.configuration.ConfigurationSection;

import java.io.File;
import java.util.HashMap;
import java.util.Map;

public class PlaceholderReplacementsConfig extends ConfigPropertyClass {

    public PlaceholderReplacementsConfig() {
        super(PRSkyblock.INSTANCE, PRSkyblock.INSTANCE.getFileLoader().loadSingleFile(new File(PRSkyblock.INSTANCE.getDataFolder(), "placeholder_replacements.yml")));
    }

    public static final ConfigProperty<Map<String, Map<String, String>>> REPLACEMENTS = new ConfigProperty<>("placeholder-replacements", config -> {
        final Map<String, Map<String, String>> result = new HashMap<>();
        if (config == null) return result;

        for (String placeholderKey : config.getKeys(false)) {
            final ConfigurationSection section = config.getConfigurationSection(placeholderKey);
            if (section == null) continue;

            final Map<String, String> valueMap = new HashMap<>();
            for (String valKey : section.getKeys(false)) {
                final String replacedVal = section.getString(valKey);
                if (replacedVal != null) {
                    valueMap.put(valKey, replacedVal);
                }
            }
            result.put(placeholderKey.toLowerCase(), valueMap);
        }
        return result;
    });

    /**
     * Finds replacement for a given placeholder key and raw output value.
     * Returns null if no replacement is specified.
     */
    public static String getReplacement(String placeholderKey, String rawValue) {
        if (placeholderKey == null || rawValue == null) return null;
        final Map<String, Map<String, String>> map = REPLACEMENTS.get();
        if (map == null) return null;

        final Map<String, String> valueMap = map.get(placeholderKey.toLowerCase());
        if (valueMap == null) return null;

        return valueMap.get(rawValue);
    }
}
