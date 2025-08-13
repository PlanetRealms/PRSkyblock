package gg.mylittleplanet.skyblock.chat.config;

import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.toolkit.config.ConfigProperty;
import gg.mylittleplanet.toolkit.config.ConfigPropertyClass;
import gg.mylittleplanet.toolkit.file.FileLoader;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

/**
 * Configuration for chat.
 * This configuration file contains settings that apply to the chat system.
 */
@ConfigPropertyClass
public class ChatConfig {
    public static final YamlConfiguration CONFIG_FILE;

    static {
        final File file = FileLoader.loadSingleFile(MLPSkyblock.INSTANCE, new File(MLPSkyblock.INSTANCE.getDataFolder(), "chat.yml"));
        CONFIG_FILE = YamlConfiguration.loadConfiguration(file);
    }

    public static final ConfigProperty<String> CHAT_FORMAT = new ConfigProperty<>(CONFIG_FILE, "chat-format");
    public static final ConfigProperty<String> MSG_SOURCE_FORMAT = new ConfigProperty<>(CONFIG_FILE, "msg-format.source");
    public static final ConfigProperty<String> MSG_TARGET_FORMAT = new ConfigProperty<>(CONFIG_FILE, "msg-format.target");
    public static final ConfigProperty<Integer> CHAT_COOLDOWN = new ConfigProperty<>(CONFIG_FILE, "chat-cooldown");

    public static final List<Pattern> REGEX_PATTERNS = new ArrayList<>();
    static {
        for (String regex : CONFIG_FILE.getStringList("regex-filters"))
            REGEX_PATTERNS.add(Pattern.compile(regex));
    }
}
