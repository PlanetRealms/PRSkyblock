package com.planetrealms.skyblock.player.lost_items;

import com.planetrealms.toolkit.config.ConfigPropertyClass;
import com.planetrealms.toolkit.config.property.ConfigItemBuilderConfigProperty;
import com.planetrealms.toolkit.config.property.ConfigProperty;

import java.io.File;
import java.util.List;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

/**
 * Configuration for lost items.
 * This configuration file contains settings that apply to the lost items system.
 */
public class PlayerLostItemsConfig extends ConfigPropertyClass {

    public PlayerLostItemsConfig() {
        super(INSTANCE, INSTANCE.getFileLoader().loadSingleFile(new File(INSTANCE.getDataFolder(), "player/player_lost_items.yml")));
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
