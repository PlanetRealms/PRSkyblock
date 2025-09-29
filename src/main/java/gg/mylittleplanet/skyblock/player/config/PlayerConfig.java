package gg.mylittleplanet.skyblock.player.config;

import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.toolkit.config.ConfigPropertyClass;
import gg.mylittleplanet.toolkit.config.property.ConfigItemBuilderConfigProperty;
import gg.mylittleplanet.toolkit.config.property.ConfigProperty;

import java.io.File;

public class PlayerConfig extends ConfigPropertyClass {

    public PlayerConfig() {
        super(MLPSkyblock.INSTANCE, MLPSkyblock.INSTANCE.getFileLoader().loadSingleFile(new File(MLPSkyblock.INSTANCE.getDataFolder(), "player/player_global_config.yml")));
    }

    public static final ConfigProperty<Integer> AFK_TIME_MILLIS = new ConfigProperty<>("afk-time-millis");
    public static final ConfigProperty<Integer> NO_MOMENTUM_TIMEOUT_MILLIS = new ConfigProperty<>("no-momentum-timeout-millis");
    public static final ConfigProperty<Integer> TP_REQUEST_EXPIRY_MILLIS = new ConfigProperty<>("tp-request-expiry-millis");
    public static final ConfigProperty<Integer> BACK_CMD_EXPIRY_MILLIS = new ConfigProperty<>("back-cmd-expiry-millis");
    public static final ConfigItemBuilderConfigProperty XP_BOTTLE_ITEM = new ConfigItemBuilderConfigProperty("xp-bottle-item");

}
