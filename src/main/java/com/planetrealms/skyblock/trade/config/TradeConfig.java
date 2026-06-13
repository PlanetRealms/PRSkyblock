package com.planetrealms.skyblock.trade.config;

import com.planetrealms.skyblock.PRSkyblock;
import com.planetrealms.toolkit.config.ConfigPropertyClass;
import com.planetrealms.toolkit.config.property.ConfigProperty;

import java.io.File;
import java.util.List;

/**
 * Configuration for trade.
 * This configuration file contains settings that apply to the trade system.
 */
public class TradeConfig extends ConfigPropertyClass {
    public static TradeConfig INSTANCE = new TradeConfig();

    public TradeConfig() {
        super(PRSkyblock.INSTANCE, PRSkyblock.INSTANCE.getFileLoader().loadSingleFile(new File(PRSkyblock.INSTANCE.getDataFolder(), "player/player_trade.yml")));
    }

    public static final ConfigProperty<Integer> TRADE_REQUEST_TIME = new ConfigProperty<>("trade-request-time");
    public static final ConfigProperty<List<String>> MONEY_OFFER_SIGN_LINES = new ConfigProperty<>("money-offer-sign-lines");
}
