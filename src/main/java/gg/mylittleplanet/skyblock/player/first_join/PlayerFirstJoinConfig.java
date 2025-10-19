package gg.mylittleplanet.skyblock.player.first_join;

import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.toolkit.config.ConfigPropertyClass;
import gg.mylittleplanet.toolkit.config.property.ConfigProperty;

import java.io.File;
import java.util.List;

public class PlayerFirstJoinConfig extends ConfigPropertyClass {

    public PlayerFirstJoinConfig() {
        super(MLPSkyblock.INSTANCE, MLPSkyblock.INSTANCE.getFileLoader().loadSingleFile(new File(MLPSkyblock.INSTANCE.getDataFolder(), "player/player_first_join.yml")));
    }

    public static ConfigProperty<List<String>> CONSOLE_COMMANDS = new ConfigProperty<>("console-commands");
}
