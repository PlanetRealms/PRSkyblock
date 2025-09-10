package gg.mylittleplanet.skyblock.trade.config;

import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.toolkit.config.ConfigPropertyClass;
import gg.mylittleplanet.toolkit.config.property.ConfigItemBuilderConfigProperty;
import gg.mylittleplanet.toolkit.config.property.ConfigProperty;
import gg.mylittleplanet.toolkit.file.FileLoader;

import java.io.File;

/**
 * Configuration for trade.
 * This configuration file contains settings that apply to the trade system.
 */
public class TradeConfig extends ConfigPropertyClass {
    public static TradeConfig INSTANCE = new TradeConfig();

    public TradeConfig() {
        super(FileLoader.loadSingleFile(MLPSkyblock.INSTANCE, new File(MLPSkyblock.INSTANCE.getDataFolder(), "player/player_trade.yml")));
    }

    public static final ConfigProperty<Integer> TRADE_REQUEST_TIME = new ConfigProperty<>("trade-request-time");

    public static final ConfigItemBuilderConfigProperty LOCAL_ACCEPTED = new ConfigItemBuilderConfigProperty("gui-items.local-accepted");
    public static final ConfigItemBuilderConfigProperty LOCAL_WAITING = new ConfigItemBuilderConfigProperty("gui-items.local-waiting");

    public static final ConfigItemBuilderConfigProperty REMOTE_ACCEPTED = new ConfigItemBuilderConfigProperty("gui-items.remote-accepted");
    public static final ConfigItemBuilderConfigProperty REMOTE_WAITING = new ConfigItemBuilderConfigProperty("gui-items.remote-waiting");

    public static final ConfigItemBuilderConfigProperty COUNTDOWN_ITEM = new ConfigItemBuilderConfigProperty("gui-items.countdown");
    public static final ConfigItemBuilderConfigProperty CANCEL_ITEM = new ConfigItemBuilderConfigProperty("gui-items.cancel");
}
