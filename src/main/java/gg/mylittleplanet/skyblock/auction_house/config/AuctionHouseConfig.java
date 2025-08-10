package gg.mylittleplanet.skyblock.auction_house.config;

import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.toolkit.builder.ConfigItemBuilder;
import gg.mylittleplanet.toolkit.config.ConfigProperty;
import gg.mylittleplanet.toolkit.config.ConfigPropertyClass;
import gg.mylittleplanet.toolkit.file.FileLoader;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;

/**
 * Global configuration for planets.
 * This configuration file contains settings that apply to all planets.
 */
@ConfigPropertyClass
public class AuctionHouseConfig {
    public static final YamlConfiguration CONFIG_FILE;

    static {
        final File file = FileLoader.loadSingleFile(MLPSkyblock.INSTANCE, new File(MLPSkyblock.INSTANCE.getDataFolder(), "auction_house.yml"));
        CONFIG_FILE = YamlConfiguration.loadConfiguration(file);
    }

    public static final ConfigProperty<Integer> EXPIRE_TIME = new ConfigProperty<>(CONFIG_FILE, "expire-time");
    public static final ConfigProperty<Integer> KEEP_HISTORY_TIME = new ConfigProperty<>(CONFIG_FILE, "keep-history-time");
    public static final ConfigProperty<String> DECIMAL_FORMAT = new ConfigProperty<>(CONFIG_FILE, "decimal-format");
    public static final ConfigProperty<Integer> DEFAULT_AUCTION_LIMIT = new ConfigProperty<>(CONFIG_FILE, "default-auction-limit");

    public static final ConfigItemBuilder RETURN_ITEM = new ConfigItemBuilder(CONFIG_FILE.getConfigurationSection("gui-items.return"));
    public static final ConfigItemBuilder MY_AUCTIONS_ITEM = new ConfigItemBuilder(CONFIG_FILE.getConfigurationSection("gui-items.my-auctions"));
    public static final ConfigItemBuilder COLLECTION_BIN_ITEM = new ConfigItemBuilder(CONFIG_FILE.getConfigurationSection("gui-items.collection-bin"));
    public static final ConfigItemBuilder CLAIM_ALL_ITEM = new ConfigItemBuilder(CONFIG_FILE.getConfigurationSection("gui-items.claim-all"));
    public static final ConfigItemBuilder REFRESH_ITEM = new ConfigItemBuilder(CONFIG_FILE.getConfigurationSection("gui-items.refresh"));
    public static final ConfigItemBuilder FILTER_ITEM = new ConfigItemBuilder(CONFIG_FILE.getConfigurationSection("gui-items.filter"));
    public static final ConfigItemBuilder HISTORY_ITEM = new ConfigItemBuilder(CONFIG_FILE.getConfigurationSection("gui-items.history"));
    public static final ConfigItemBuilder INFO_ITEM = new ConfigItemBuilder(CONFIG_FILE.getConfigurationSection("gui-items.info"));


    public static final ConfigItemBuilder NEXT_PAGE = new ConfigItemBuilder(CONFIG_FILE.getConfigurationSection("gui-items.next-page"));
    public static final ConfigItemBuilder PREVIOUS_PAGE = new ConfigItemBuilder(CONFIG_FILE.getConfigurationSection("gui-items.previous-page"));

    public static final ConfigItemBuilder ACCEPT_PURCHASE = new ConfigItemBuilder(CONFIG_FILE.getConfigurationSection("gui-items.accept-purchase"));
    public static final ConfigItemBuilder CANCEL_PURCHASE = new ConfigItemBuilder(CONFIG_FILE.getConfigurationSection("gui-items.cancel-purchase"));
}
