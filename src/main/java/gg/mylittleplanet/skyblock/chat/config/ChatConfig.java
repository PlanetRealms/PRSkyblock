package gg.mylittleplanet.skyblock.chat.config;

import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.toolkit.config.ConfigPropertyClass;
import gg.mylittleplanet.toolkit.config.property.ConfigProperty;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

/**
 * Configuration for chat.
 * This configuration file contains settings that apply to the chat system.
 */
public class ChatConfig extends ConfigPropertyClass {
    public static ChatConfig INSTANCE;

    public ChatConfig() {
        super(MLPSkyblock.INSTANCE, MLPSkyblock.INSTANCE.getFileLoader().loadSingleFile(new File(MLPSkyblock.INSTANCE.getDataFolder(), "chat.yml")));
        INSTANCE = this;
    }

    public static final ConfigProperty<String> CHAT_FORMAT = new ConfigProperty<>("chat-format");
    public static final ConfigProperty<String> MSG_SOURCE_FORMAT = new ConfigProperty<>("msg-format.source");
    public static final ConfigProperty<String> MSG_TARGET_FORMAT = new ConfigProperty<>("msg-format.target");
    public static final ConfigProperty<String> MSG_SPY_FORMAT = new ConfigProperty<>("msg-format.spy");
    public static final ConfigProperty<Integer> CHAT_COOLDOWN = new ConfigProperty<>("chat-cooldown");

    public static final ConfigProperty<List<Pattern>> REGEX_PATTERNS = new ConfigProperty<>("regex-filters", config -> {
        List<Pattern> patterns = new ArrayList<>();
        for (String regex : config.getStringList("regex-filters"))
            patterns.add(Pattern.compile(regex));
        return patterns;
    });
}
