package gg.mylittleplanet.skyblock.auction_house.config;

import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.toolkit.config.ConfigPropertyClass;
import gg.mylittleplanet.toolkit.config.property.ConfigItemBuilderConfigProperty;
import gg.mylittleplanet.toolkit.config.property.ConfigProperty;

import java.io.File;
import java.util.List;

/**
 * Configuration for auction house.
 * This configuration file contains settings that apply to the auction house.
 */
public class AuctionHouseConfig extends ConfigPropertyClass {

    public AuctionHouseConfig() {
        super(MLPSkyblock.INSTANCE, MLPSkyblock.INSTANCE.getFileLoader().loadSingleFile(new File(MLPSkyblock.INSTANCE.getDataFolder(), "auction_house.yml")));
    }

    public static final ConfigProperty<Integer> EXPIRE_TIME = new ConfigProperty<>("expire-time");
    public static final ConfigProperty<Integer> KEEP_HISTORY_TIME = new ConfigProperty<>("keep-history-time");
    public static final ConfigProperty<String> DECIMAL_FORMAT = new ConfigProperty<>("decimal-format");
    public static final ConfigProperty<Integer> DEFAULT_AUCTION_LIMIT = new ConfigProperty<>("default-auction-limit");
    public static final ConfigProperty<Integer> COLLECTION_BIN_TIME = new ConfigProperty<>("collection-bin-time");
    public static final ConfigProperty<String> NO_SEARCH_FILTER_PLACEHOLDER = new ConfigProperty<>("no-search-filter-placeholder");

    public static final ConfigProperty<String> CONFIRM_LISTING_GUI_TITLE = new ConfigProperty<>("gui-titles.confirm-listing");
    public static final ConfigProperty<String> CONFIRM_PURCHASE_GUI_TITLE = new ConfigProperty<>("gui-titles.confirm-purchase");

    public static final ConfigItemBuilderConfigProperty ACCEPT_PURCHASE = new ConfigItemBuilderConfigProperty("gui-items.accept-purchase");
    public static final ConfigItemBuilderConfigProperty CANCEL_PURCHASE = new ConfigItemBuilderConfigProperty("gui-items.cancel-purchase");

    public static final ConfigItemBuilderConfigProperty ACCEPT_LISTING = new ConfigItemBuilderConfigProperty("gui-items.accept-listing");
    public static final ConfigItemBuilderConfigProperty CANCEL_LISTING = new ConfigItemBuilderConfigProperty("gui-items.cancel-listing");

    public static final ConfigProperty<List<String>> AUCTION_BUY_LORE = new ConfigProperty<>("auction-buy-lore");
    public static final ConfigProperty<List<String>> AUCTION_CANCEL_LORE = new ConfigProperty<>("auction-cancel-lore");
    public static final ConfigProperty<List<String>> AUCTION_CLAIM_LORE = new ConfigProperty<>("auction-claim-lore");
    public static final ConfigProperty<List<String>> AUCTION_HISTORY_LORE = new ConfigProperty<>("auction-history-lore");
}
