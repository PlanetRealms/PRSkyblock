package com.planetrealms.skyblock.player.chat.filter.ai.config;

import com.planetrealms.toolkit.config.ConfigPropertyClass;
import com.planetrealms.toolkit.config.property.ConfigProperty;

import java.io.File;
import java.util.List;
import java.util.Locale;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

/**
 * Configuration for the baseline AI chat filter word list.
 *
 * <p>These filters are loaded into memory on startup before filters learned by the AI.
 * They are not persisted to MongoDB unless the AI later learns an additional spelling
 * variant for the same canonical filter.</p>
 */
public class AiChatFilterWordsConfig extends ConfigPropertyClass {

    public AiChatFilterWordsConfig() {
        super(
                INSTANCE,
                INSTANCE.getFileLoader().loadSingleFile(
                        new File(INSTANCE.getDataFolder(), "player/ai_chat_filter_words.yml")
                )
        );
    }

    public static final ConfigProperty<List<String>> WORDS = new ConfigProperty<>(
            "words",
            config -> config.getStringList("words").stream()
                    .map(word -> word.toLowerCase(Locale.ROOT).trim())
                    .filter(word -> !word.isBlank())
                    .distinct()
                    .toList()
    );
}
