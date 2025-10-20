package gg.mylittleplanet.skyblock.trade.config;

import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.toolkit.config.ConfigPropertyClass;
import gg.mylittleplanet.toolkit.config.property.ConfigProperty;

import java.io.File;
import java.util.List;

/**
 * Configuration for trade.
 * This configuration file contains settings that apply to the trade system.
 */
public class TradeConfig extends ConfigPropertyClass {
    public static TradeConfig INSTANCE = new TradeConfig();

    public TradeConfig() {
        super(MLPSkyblock.INSTANCE, MLPSkyblock.INSTANCE.getFileLoader().loadSingleFile(new File(MLPSkyblock.INSTANCE.getDataFolder(), "player/player_trade.yml")));
    }

    public static final ConfigProperty<Integer> TRADE_REQUEST_TIME = new ConfigProperty<>("trade-request-time");
    public static final ConfigProperty<List<String>> MONEY_OFFER_SIGN_LINES = new ConfigProperty<>("money-offer-sign-lines");
}
