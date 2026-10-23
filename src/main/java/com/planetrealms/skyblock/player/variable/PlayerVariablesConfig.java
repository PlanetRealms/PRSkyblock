package com.planetrealms.skyblock.player.variable;

import com.planetrealms.protocol.logging.DebugSourceImpl;
import com.planetrealms.skyblock.PRSkyblock;
import com.planetrealms.toolkit.config.ConfigPropertyClass;
import com.planetrealms.toolkit.config.property.ConfigProperty;
import org.bukkit.configuration.ConfigurationSection;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.io.File;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

import static com.planetrealms.skyblock.PRSkyblock.DEBUG_LOGGER;

/**
 * Whitelist of persistent player variables and their fallback values.
 * Values from this config are reloaded through the normal /adminpr reload flow.
 */
public class PlayerVariablesConfig extends ConfigPropertyClass {
    public PlayerVariablesConfig() {
        super(PRSkyblock.INSTANCE, PRSkyblock.INSTANCE.getFileLoader().loadSingleFile(
                new File(PRSkyblock.INSTANCE.getDataFolder(), "player_variables.yml")
        ));
    }

    private static final ConfigProperty<Map<String, String>> VARIABLES = new ConfigProperty<>("variables", config -> {
        final ConfigurationSection section = config.getConfigurationSection("variables");
        if (section == null) return Map.of();

        final Map<String, String> defaults = new LinkedHashMap<>();
        // Traverse nested sections too, so a key such as cosmetics.name_color works.
        for (String key : section.getKeys(true)) {
            final ConfigurationSection definition = section.getConfigurationSection(key);
            if (definition == null || !definition.contains("default", true)) continue;
            
            if (!key.matches("[a-z0-9_.-]{1,64}") || !definition.isString("default")) {
                DEBUG_LOGGER.error(
                        DebugSourceImpl.CONFIG,
                        "Invalid player variable '" + key + "' in player_variables.yml; "
                                + "keys must be 1-64 characters (a-z, 0-9, _, ., -) and have a string default."
                );
                continue;
            }

            final String defaultValue = definition.getString("default");
            if (defaults.putIfAbsent(key, defaultValue) != null)
                DEBUG_LOGGER.error(
                        DebugSourceImpl.CONFIG,
                        "Duplicate player variable: " + key
                );
        }
        return Collections.unmodifiableMap(defaults);
    });

    public static boolean isDefined(@NotNull String key) {
        return VARIABLES.get().containsKey(key.toLowerCase(Locale.ROOT));
    }

    public static @Nullable String getDefaultValue(@NotNull String key) {
        return VARIABLES.get().get(key.toLowerCase(Locale.ROOT));
    }

    public static @NotNull Set<String> getKeys() {
        return VARIABLES.get().keySet();
    }
}
