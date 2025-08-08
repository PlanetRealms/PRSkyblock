package gg.mylittleplanet.skyblock.config;

import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.toolkit.builder.ConfigItemBuilder;
import gg.mylittleplanet.toolkit.config.ConfigProperty;
import gg.mylittleplanet.toolkit.config.ConfigPropertyClass;
import gg.mylittleplanet.toolkit.file.FileLoader;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;

@ConfigPropertyClass
public class MLPConfig {
    public static final YamlConfiguration CONFIG_FILE;

    static {
        final File file = FileLoader.loadSingleFile(MLPSkyblock.INSTANCE, new File(MLPSkyblock.INSTANCE.getDataFolder(), "config.yml"));
        CONFIG_FILE = YamlConfiguration.loadConfiguration(file);
    }

    public static final ConfigProperty<String> SERVER_ID = new ConfigProperty<>(CONFIG_FILE, "server-id");

    public static class Auctions {
        public static final ConfigProperty<Integer> EXPIRE_TIME = new ConfigProperty<>(CONFIG_FILE, "auction.expire-time");
        public static final ConfigProperty<String> DECIMAL_FORMAT = new ConfigProperty<>(CONFIG_FILE, "auction.decimal-format");

        public static final ConfigItemBuilder RETURN_ITEM = new ConfigItemBuilder(CONFIG_FILE.getConfigurationSection("auction.gui-items.return"));
        public static final ConfigItemBuilder MY_AUCTIONS_ITEM = new ConfigItemBuilder(CONFIG_FILE.getConfigurationSection("auction.gui-items.my-auctions"));
        public static final ConfigItemBuilder COLLECTION_BIN_ITEM = new ConfigItemBuilder(CONFIG_FILE.getConfigurationSection("auction.gui-items.collection-bin"));
        public static final ConfigItemBuilder CLAIM_ALL_ITEM = new ConfigItemBuilder(CONFIG_FILE.getConfigurationSection("auction.gui-items.claim-all"));
        public static final ConfigItemBuilder REFRESH_ITEM = new ConfigItemBuilder(CONFIG_FILE.getConfigurationSection("auction.gui-items.refresh"));

        public static final ConfigItemBuilder NEXT_PAGE = new ConfigItemBuilder(CONFIG_FILE.getConfigurationSection("auction.gui-items.next-page"));
        public static final ConfigItemBuilder PREVIOUS_PAGE = new ConfigItemBuilder(CONFIG_FILE.getConfigurationSection("auction.gui-items.previous-page"));

        public static final ConfigItemBuilder ACCEPT_PURCHASE = new ConfigItemBuilder(CONFIG_FILE.getConfigurationSection("auction.gui-items.accept-purchase"));
        public static final ConfigItemBuilder CANCEL_PURCHASE = new ConfigItemBuilder(CONFIG_FILE.getConfigurationSection("auction.gui-items.cancel-purchase"));

    }

    public static class MongoDB {
        public static final ConfigProperty<String> HOST = new ConfigProperty<>(CONFIG_FILE, "mongodb.host");
        public static final ConfigProperty<Integer> PORT = new ConfigProperty<>(CONFIG_FILE, "mongodb.port");
        public static final ConfigProperty<String> AUTH = new ConfigProperty<>(CONFIG_FILE, "mongodb.auth");
        public static final ConfigProperty<String> USERNAME = new ConfigProperty<>(CONFIG_FILE, "mongodb.username");
        public static final ConfigProperty<String> PASSWORD = new ConfigProperty<>(CONFIG_FILE, "mongodb.password");
        public static final ConfigProperty<String> DATABASE = new ConfigProperty<>(CONFIG_FILE, "mongodb.database");
        public static final ConfigProperty<String> URI = new ConfigProperty<>(CONFIG_FILE, "mongodb.uri");
    }

    public static class RabbitMQ {
        public static final ConfigProperty<String> HOST = new ConfigProperty<>(CONFIG_FILE, "rabbitmq.host");
        public static final ConfigProperty<Integer> PORT = new ConfigProperty<>(CONFIG_FILE, "rabbitmq.port");
        public static final ConfigProperty<String> USERNAME = new ConfigProperty<>(CONFIG_FILE, "rabbitmq.username");
        public static final ConfigProperty<String> PASSWORD = new ConfigProperty<>(CONFIG_FILE, "rabbitmq.password");
        public static final ConfigProperty<String> EVENTS_EXCHANGE = new ConfigProperty<>(CONFIG_FILE, "rabbitmq.events-exchange");
    }
}
