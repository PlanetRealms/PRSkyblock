package com.planetrealms.skyblock.player.first_join;

import com.planetrealms.skyblock.PRSkyblock;
import com.planetrealms.toolkit.config.ConfigPropertyClass;
import com.planetrealms.toolkit.config.property.ConfigProperty;

import java.io.File;
import java.util.List;

public class PlayerFirstJoinConfig extends ConfigPropertyClass {

    public PlayerFirstJoinConfig() {
        super(PRSkyblock.INSTANCE, PRSkyblock.INSTANCE.getFileLoader().loadSingleFile(new File(PRSkyblock.INSTANCE.getDataFolder(), "player/chat/player_first_join.yml")));
    }

    public static ConfigProperty<List<String>> CONSOLE_COMMANDS = new ConfigProperty<>("console-commands");
}
