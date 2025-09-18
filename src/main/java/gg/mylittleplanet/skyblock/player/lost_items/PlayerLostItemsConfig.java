package gg.mylittleplanet.skyblock.player.lost_items;

import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.toolkit.config.ConfigPropertyClass;
import gg.mylittleplanet.toolkit.config.property.ConfigItemBuilderConfigProperty;
import gg.mylittleplanet.toolkit.config.property.ConfigProperty;
import gg.mylittleplanet.toolkit.file.FileLoader;

import java.io.File;
import java.util.List;

/**
 * Configuration for chat.
 * This configuration file contains settings that apply to the chat system.
 */
public class PlayerLostItemsConfig extends ConfigPropertyClass {
    public static PlayerLostItemsConfig INSTANCE;

    public PlayerLostItemsConfig() {
        super(MLPSkyblock.INSTANCE, FileLoader.loadSingleFile(MLPSkyblock.INSTANCE, new File(MLPSkyblock.INSTANCE.getDataFolder(), "player/player_lost_items.yml")));
        INSTANCE = this;
    }

    public static final ConfigProperty<Integer> ITEM_EXPIRY_MILLIS = new ConfigProperty<>("item-expiry-millis");

    public static class GUI {
        public static final ConfigProperty<String> TITLE = new ConfigProperty<>("gui.title");
        public static final ConfigProperty<List<String>> ITEM_APPEND_LORE = new ConfigProperty<>("gui.item-append-lore");
        public static final ConfigItemBuilderConfigProperty CLEAR_BUTTON = new ConfigItemBuilderConfigProperty("gui.clear-button");
        public static final ConfigItemBuilderConfigProperty NEXT_PAGE_BUTTON = new ConfigItemBuilderConfigProperty("gui.next-page-button");
        public static final ConfigItemBuilderConfigProperty PREVIOUS_PAGE_BUTTON = new ConfigItemBuilderConfigProperty("gui.previous-page-button");
    }

}
