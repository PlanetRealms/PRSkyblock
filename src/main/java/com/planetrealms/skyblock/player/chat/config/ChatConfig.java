package com.planetrealms.skyblock.player.chat.config;

import com.planetrealms.toolkit.config.ConfigPropertyClass;
import com.planetrealms.toolkit.config.property.ConfigProperty;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

/**
 * Configuration for chat.
 * This configuration file contains settings that apply to the chat system.
 */
public class ChatConfig extends ConfigPropertyClass {

    public ChatConfig() {
        super(INSTANCE, INSTANCE.getFileLoader().loadSingleFile(new File(INSTANCE.getDataFolder(), "player/player_chat.yml")));
    }

    public static final ConfigProperty<String> CHAT_FORMAT = new ConfigProperty<>("chat-format");
    public static final ConfigProperty<String> MSG_SOURCE_FORMAT = new ConfigProperty<>("msg-format.source");
    public static final ConfigProperty<String> MSG_TARGET_FORMAT = new ConfigProperty<>("msg-format.target");
    public static final ConfigProperty<String> MSG_SPY_FORMAT = new ConfigProperty<>("msg-format.spy");
    public static final ConfigProperty<Integer> CHAT_SPAM_COOLDOWN = new ConfigProperty<>("chat-spam-cooldown");

    public static final ConfigProperty<List<Pattern>> REGEX_PATTERNS = new ConfigProperty<>("regex-filters", config -> {
        List<Pattern> patterns = new ArrayList<>();
        for (String regex : config.getStringList("regex-filters"))
            patterns.add(Pattern.compile(regex));
        return patterns;
    });

    public static final ConfigProperty<String> PLANET_CHAT_FORMAT = new ConfigProperty<>("planet-chat.format");
    public static final ConfigProperty<String> PLANET_CHAT_SPY_PREFIX = new ConfigProperty<>("planet-chat.spy-prefix");

    public static final ConfigProperty<Boolean> MENTIONS_ENABLED = new ConfigProperty<>("mentions.enabled");
    public static final ConfigProperty<String> MENTIONS_PERMISSION = new ConfigProperty<>("mentions.permission");
    public static final ConfigProperty<String> MENTIONS_HIGHLIGHT_FORMAT = new ConfigProperty<>("mentions.highlight-format");
    public static final ConfigProperty<Boolean> MENTIONS_SOUND_ENABLED = new ConfigProperty<>("mentions.sound.enabled");
    public static final ConfigProperty<String> MENTIONS_SOUND_NAME = new ConfigProperty<>("mentions.sound.name");
    public static final ConfigProperty<Double> MENTIONS_SOUND_VOLUME = new ConfigProperty<>("mentions.sound.volume");
    public static final ConfigProperty<Double> MENTIONS_SOUND_PITCH = new ConfigProperty<>("mentions.sound.pitch");

    public static final ConfigProperty<Boolean> TRANSFORMATIONS_ENABLED = new ConfigProperty<>("transformations.enabled");

    public static final ConfigProperty<Boolean> LINKS_ENABLED = new ConfigProperty<>("links.enabled");
    public static final ConfigProperty<String> LINKS_PERMISSION = new ConfigProperty<>("links.permission");
    public static final ConfigProperty<String> LINKS_FORMAT = new ConfigProperty<>("links.format");
    public static final ConfigProperty<String> LINKS_HOVER = new ConfigProperty<>("links.hover");
}
