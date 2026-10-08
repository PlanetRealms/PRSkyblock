package com.planetrealms.skyblock.player.chat.config;

import com.planetrealms.toolkit.config.ConfigPropertyClass;
import com.planetrealms.toolkit.config.property.ConfigProperty;
import org.bukkit.configuration.ConfigurationSection;
import org.jetbrains.annotations.Nullable;

import java.io.File;
import java.util.*;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

/**
 * Configuration for chat.
 * This configuration file contains settings that apply to the chat system.
 */
public class ChatConfig extends ConfigPropertyClass {

    public ChatConfig() {
        super(INSTANCE, INSTANCE.getFileLoader().loadSingleFile(new File(INSTANCE.getDataFolder(), "player/chat/player_chat.yml")));
    }

    public static final ConfigProperty<String> CHAT_FORMAT = new ConfigProperty<>("chat-format");
    public static final ConfigProperty<String> MSG_SOURCE_FORMAT = new ConfigProperty<>("msg-format.source");
    public static final ConfigProperty<String> MSG_TARGET_FORMAT = new ConfigProperty<>("msg-format.target");
    public static final ConfigProperty<String> MSG_SPY_FORMAT = new ConfigProperty<>("msg-format.spy");

    public static final ConfigProperty<String> PLANET_CHAT_FORMAT = new ConfigProperty<>("planet-chat.format");
    public static final ConfigProperty<String> PLANET_CHAT_SPY_PREFIX = new ConfigProperty<>("planet-chat.spy-prefix");

    public static final ConfigProperty<String> ITEM_TOKEN = new ConfigProperty<>("item.token");

    public static final ConfigProperty<Boolean> MENTIONS_ENABLED = new ConfigProperty<>("mentions.enabled");
    public static final ConfigProperty<String> MENTIONS_CHARACTER = new ConfigProperty<>("mentions.character");
    public static final ConfigProperty<String> MENTIONS_HIGHLIGHT_FORMAT = new ConfigProperty<>("mentions.highlight-format");
    public static final ConfigProperty<Boolean> MENTIONS_SOUND_ENABLED = new ConfigProperty<>("mentions.sound.enabled");
    public static final ConfigProperty<String> MENTIONS_SOUND_NAME = new ConfigProperty<>("mentions.sound.name");
    public static final ConfigProperty<Double> MENTIONS_SOUND_VOLUME = new ConfigProperty<>("mentions.sound.volume");
    public static final ConfigProperty<Double> MENTIONS_SOUND_PITCH = new ConfigProperty<>("mentions.sound.pitch");

    public static final ConfigProperty<List<TransformationGroup>> TRANSFORMATIONS_GROUPS = new ConfigProperty<>("transformations.groups", config -> {
        final List<TransformationGroup> groups = new ArrayList<>();
        final ConfigurationSection section = config.getConfigurationSection("transformations.groups");
        for (final String groupKey : section.getKeys(false)) {
            final ConfigurationSection groupSec = section.getConfigurationSection(groupKey);
            if (groupSec == null) continue;

            final @Nullable String permission = groupSec.getString("permission");
            final Map<String, String> mappings = new HashMap<>();

            final ConfigurationSection mappingsSec = groupSec.getConfigurationSection("mappings");
            for (String shortcut : mappingsSec.getKeys(false)) {
                final String value = mappingsSec.getString(shortcut);
                if (value == null)
                    throw new IllegalArgumentException("Mapping value for shortcut '" + shortcut + "' in group '" + groupKey + "' is null.");

                mappings.put(shortcut, value);
            }

            groups.add(new TransformationGroup(groupKey, permission, mappings));
        }

        return Collections.unmodifiableList(groups);
    });

    public static final ConfigProperty<Boolean> LINKS_ENABLED = new ConfigProperty<>("links.enabled");
    public static final ConfigProperty<String> LINKS_FORMAT = new ConfigProperty<>("links.format");
    public static final ConfigProperty<String> LINKS_HOVER = new ConfigProperty<>("links.hover");

    public static final ConfigProperty<Boolean> ANTI_SPAM_ENABLED = new ConfigProperty<>("anti-spam.enabled");
    public static final ConfigProperty<Integer> ANTI_SPAM_COOLDOWN_MS = new ConfigProperty<>("anti-spam.cooldown-ms");
    public static final ConfigProperty<Double> ANTI_SPAM_SIMILARITY_THRESHOLD = new ConfigProperty<>("anti-spam.similarity-threshold");
    public static final ConfigProperty<String> ANTI_SPAM_SIMILARITY_MESSAGE = new ConfigProperty<>("anti-spam.similarity-message");
    public static final ConfigProperty<String> ANTI_SPAM_COOLDOWN_MESSAGE = new ConfigProperty<>("anti-spam.cooldown-message");

    public static final ConfigProperty<Boolean> CAPS_FILTER_ENABLED = new ConfigProperty<>("caps-filter.enabled");
    public static final ConfigProperty<Integer> CAPS_FILTER_MIN_LENGTH = new ConfigProperty<>("caps-filter.min-length");
    public static final ConfigProperty<Double> CAPS_FILTER_PERCENTAGE_THRESHOLD = new ConfigProperty<>("caps-filter.percentage-threshold");
    public static final ConfigProperty<String> CAPS_FILTER_MESSAGE = new ConfigProperty<>("caps-filter.message");
    public static final ConfigProperty<Boolean> CAPS_FILTER_SOUND_ENABLED = new ConfigProperty<>("caps-filter.sound.enabled");
    public static final ConfigProperty<String> CAPS_FILTER_SOUND_NAME = new ConfigProperty<>("caps-filter.sound.name");
    public static final ConfigProperty<Double> CAPS_FILTER_SOUND_VOLUME = new ConfigProperty<>("caps-filter.sound.volume");
    public static final ConfigProperty<Double> CAPS_FILTER_SOUND_PITCH = new ConfigProperty<>("caps-filter.sound.pitch");

    public static final ConfigProperty<Boolean> AI_FILTER_ENABLED = new ConfigProperty<>("ai-filter.enabled");
    public static final ConfigProperty<String> AI_FILTER_MODEL = new ConfigProperty<>("ai-filter.model");
    public static final ConfigProperty<String> AI_FILTER_API_KEY = new ConfigProperty<>("ai-filter.api-key");
    public static final ConfigProperty<String> AI_FILTER_REPLACEMENT_CHARACTER = new ConfigProperty<>("ai-filter.replacement-character");
    public static final ConfigProperty<Integer> AI_FILTER_OFFENCE_WINDOW_MS = new ConfigProperty<>("ai-filter.offence-window-ms");
    public static final ConfigProperty<Map<Integer, List<String>>> AI_FILTER_ACTIONS = new ConfigProperty<>("ai-filter.actions", config -> {
        final ConfigurationSection section = config.getConfigurationSection("ai-filter.actions");
        if (section == null)
            return Map.of();

        final Map<Integer, List<String>> actions = new TreeMap<>();
        for (final String levelKey : section.getKeys(false)) {
            final int level;
            try {
                level = Integer.parseInt(levelKey);
            } catch (NumberFormatException exception) {
                throw new IllegalArgumentException("Invalid AI filter offence action level: " + levelKey, exception);
            }

            if (level < 1)
                throw new IllegalArgumentException("AI filter offence action levels must be at least 1: " + level);

            actions.put(level, List.copyOf(section.getStringList(levelKey)));
        }

        return Collections.unmodifiableMap(actions);
    });

    public static final ConfigProperty<Boolean> ANTI_ADVERTISING_ENABLED = new ConfigProperty<>("anti-advertising.enabled");
    public static final ConfigProperty<String> ANTI_ADVERTISING_REPLACEMENT_CHARACTER = new ConfigProperty<>("anti-advertising.replacement-character");
    public static final ConfigProperty<List<String>> ANTI_ADVERTISING_WHITELIST = new ConfigProperty<>("anti-advertising.whitelist");
    public static final ConfigProperty<String> ANTI_ADVERTISING_MESSAGE = new ConfigProperty<>("anti-advertising.message");
    public static final ConfigProperty<Boolean> ANTI_ADVERTISING_SOUND_ENABLED = new ConfigProperty<>("anti-advertising.sound.enabled");
    public static final ConfigProperty<String> ANTI_ADVERTISING_SOUND_NAME = new ConfigProperty<>("anti-advertising.sound.name");
    public static final ConfigProperty<Double> ANTI_ADVERTISING_SOUND_VOLUME = new ConfigProperty<>("anti-advertising.sound.volume");
    public static final ConfigProperty<Double> ANTI_ADVERTISING_SOUND_PITCH = new ConfigProperty<>("anti-advertising.sound.pitch");
}
