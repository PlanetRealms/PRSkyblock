package com.planetrealms.skyblock.player.chat.filter.ai.config;

import com.planetrealms.toolkit.config.ConfigPropertyClass;
import com.planetrealms.toolkit.config.property.ConfigProperty;
import org.bukkit.configuration.ConfigurationSection;

import java.io.File;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

/**
 * Configuration for context-sensitive AI chat filter aliases.
 *
 * <p>Entries in this file are canonical learned filters which must not be matched blindly
 * inside a larger message. Their aliases are shorthand forms that represent the same phrase
 * but cannot be derived by the normal character-obfuscation matcher. When a canonical filter
 * is present here, the local matcher only handles the complete phrase or one of its aliases;
 * messages containing additional context are left to the AI classifier.</p>
 */
public class AiChatFilterAliasesConfig extends ConfigPropertyClass {

    public AiChatFilterAliasesConfig() {
        super(
                INSTANCE,
                INSTANCE.getFileLoader().loadSingleFile(
                        new File(INSTANCE.getDataFolder(), "player/ai_chat_filter_aliases.yml")
                )
        );
    }

    public static final ConfigProperty<Map<String, List<String>>> CONTEXTUAL_ALIASES = new ConfigProperty<>(
            "contextual-aliases",
            config -> {
                final ConfigurationSection section = config.getConfigurationSection("contextual-aliases");
                if (section == null)
                    return Map.of();

                final Map<String, List<String>> aliases = new HashMap<>();
                for (final String canonicalFilter : section.getKeys(false))
                    aliases.put(
                            canonicalFilter.toLowerCase(Locale.ROOT).trim(),
                            List.copyOf(section.getStringList(canonicalFilter))
                    );

                return Collections.unmodifiableMap(aliases);
            }
    );
}
