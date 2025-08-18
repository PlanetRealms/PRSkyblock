package gg.mylittleplanet.skyblock.trade.config;

import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.toolkit.builder.ConfigItemBuilder;
import gg.mylittleplanet.toolkit.config.ConfigProperty;
import gg.mylittleplanet.toolkit.config.ConfigPropertyClass;
import gg.mylittleplanet.toolkit.file.FileLoader;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;

/**
 * Configuration for trade.
 * This configuration file contains settings that apply to the trade system.
 */
@ConfigPropertyClass
public class TradeConfig {
    public static final YamlConfiguration CONFIG_FILE;

    static {
        final File file = FileLoader.loadSingleFile(MLPSkyblock.INSTANCE, new File(MLPSkyblock.INSTANCE.getDataFolder(), "player/player_trade.yml"));
        CONFIG_FILE = YamlConfiguration.loadConfiguration(file);
    }

    public static final ConfigProperty<Integer> TRADE_REQUEST_TIME = new ConfigProperty<>(CONFIG_FILE, "trade-request-time");

    public static final ConfigItemBuilder LOCAL_ACCEPTED = new ConfigItemBuilder(CONFIG_FILE.getConfigurationSection("gui-items.local-accepted"));
    public static final ConfigItemBuilder LOCAL_WAITING = new ConfigItemBuilder(CONFIG_FILE.getConfigurationSection("gui-items.local-waiting"));

    public static final ConfigItemBuilder REMOTE_ACCEPTED = new ConfigItemBuilder(CONFIG_FILE.getConfigurationSection("gui-items.remote-accepted"));
    public static final ConfigItemBuilder REMOTE_WAITING = new ConfigItemBuilder(CONFIG_FILE.getConfigurationSection("gui-items.remote-waiting"));

    public static final ConfigItemBuilder COUNTDOWN_ITEM = new ConfigItemBuilder(CONFIG_FILE.getConfigurationSection("gui-items.countdown"));
    public static final ConfigItemBuilder CANCEL_ITEM = new ConfigItemBuilder(CONFIG_FILE.getConfigurationSection("gui-items.cancel"));
}
