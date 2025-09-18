package gg.mylittleplanet.skyblock.auction_house.config;

import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.toolkit.config.ConfigPropertyClass;
import gg.mylittleplanet.toolkit.config.property.ConfigItemBuilderConfigProperty;
import gg.mylittleplanet.toolkit.config.property.ConfigProperty;
import gg.mylittleplanet.toolkit.file.FileLoader;

import java.io.File;
import java.util.List;

/**
 * Configuration for auction house.
 * This configuration file contains settings that apply to the auction house.
 */
public class AuctionHouseConfig extends ConfigPropertyClass {
    public static AuctionHouseConfig INSTANCE;

    public AuctionHouseConfig() {
        super(MLPSkyblock.INSTANCE, FileLoader.loadSingleFile(MLPSkyblock.INSTANCE, new File(MLPSkyblock.INSTANCE.getDataFolder(), "auction_house.yml")));
        INSTANCE = this;
    }

    public static final ConfigProperty<Integer> EXPIRE_TIME = new ConfigProperty<>("expire-time");
    public static final ConfigProperty<Integer> KEEP_HISTORY_TIME = new ConfigProperty<>("keep-history-time");
    public static final ConfigProperty<String> DECIMAL_FORMAT = new ConfigProperty<>("decimal-format");
    public static final ConfigProperty<Integer> DEFAULT_AUCTION_LIMIT = new ConfigProperty<>("default-auction-limit");

    public static final ConfigProperty<String> AUCTION_HISTORY_GUI_TITLE = new ConfigProperty<>("gui-titles.auction-history");
    public static final ConfigProperty<String> AUCTION_HOUSE_GUI_TITLE = new ConfigProperty<>("gui-titles.auction-house");
    public static final ConfigProperty<String> COLLECTION_BIN_GUI_TITLE = new ConfigProperty<>("gui-titles.collection-bin");
    public static final ConfigProperty<String> CONFIRM_LISTING_GUI_TITLE = new ConfigProperty<>("gui-titles.confirm-listing");
    public static final ConfigProperty<String> CONFIRM_PURCHASE_GUI_TITLE = new ConfigProperty<>("gui-titles.confirm-purchase");
    public static final ConfigProperty<String> MY_AUCTION_ITEMS_GUI_TITLE = new ConfigProperty<>("gui-titles.my-auction-items");

    public static final ConfigItemBuilderConfigProperty RETURN_ITEM = new ConfigItemBuilderConfigProperty("gui-items.return");
    public static final ConfigItemBuilderConfigProperty MY_AUCTIONS_ITEM = new ConfigItemBuilderConfigProperty("gui-items.my-auctions");
    public static final ConfigItemBuilderConfigProperty COLLECTION_BIN_ITEM = new ConfigItemBuilderConfigProperty("gui-items.collection-bin");
    public static final ConfigItemBuilderConfigProperty CLAIM_ALL_ITEM = new ConfigItemBuilderConfigProperty("gui-items.claim-all");
    public static final ConfigItemBuilderConfigProperty REFRESH_ITEM = new ConfigItemBuilderConfigProperty("gui-items.refresh");
    public static final ConfigItemBuilderConfigProperty FILTER_ITEM = new ConfigItemBuilderConfigProperty("gui-items.filter");
    public static final ConfigItemBuilderConfigProperty HISTORY_ITEM = new ConfigItemBuilderConfigProperty("gui-items.history");
    public static final ConfigItemBuilderConfigProperty INFO_ITEM = new ConfigItemBuilderConfigProperty("gui-items.info");

    public static final ConfigItemBuilderConfigProperty NEXT_PAGE = new ConfigItemBuilderConfigProperty("gui-items.next-page");
    public static final ConfigItemBuilderConfigProperty PREVIOUS_PAGE = new ConfigItemBuilderConfigProperty("gui-items.previous-page");

    public static final ConfigItemBuilderConfigProperty ACCEPT_PURCHASE = new ConfigItemBuilderConfigProperty("gui-items.accept-purchase");
    public static final ConfigItemBuilderConfigProperty CANCEL_PURCHASE = new ConfigItemBuilderConfigProperty("gui-items.cancel-purchase");

    public static final ConfigItemBuilderConfigProperty ACCEPT_LISTING = new ConfigItemBuilderConfigProperty("gui-items.accept-listing");
    public static final ConfigItemBuilderConfigProperty CANCEL_LISTING = new ConfigItemBuilderConfigProperty("gui-items.cancel-listing");

    public static final ConfigProperty<List<String>> AUCTION_BUY_LORE = new ConfigProperty<>("auction-buy-lore");
    public static final ConfigProperty<List<String>> AUCTION_CANCEL_LORE = new ConfigProperty<>("auction-cancel-lore");
    public static final ConfigProperty<List<String>> AUCTION_CLAIM_LORE = new ConfigProperty<>("auction-claim-lore");
    public static final ConfigProperty<List<String>> AUCTION_HISTORY_LORE = new ConfigProperty<>("auction-history-lore");
}
