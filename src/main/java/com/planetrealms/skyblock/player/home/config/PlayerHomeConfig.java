package com.planetrealms.skyblock.player.home.config;

import com.planetrealms.skyblock.PRSkyblock;
import com.planetrealms.toolkit.config.ConfigPropertyClass;
import com.planetrealms.toolkit.config.property.ConfigProperty;
import org.bukkit.Material;

import java.io.File;

public class PlayerHomeConfig extends ConfigPropertyClass {

    public PlayerHomeConfig() {
        super(PRSkyblock.INSTANCE, PRSkyblock.INSTANCE.getFileLoader().loadSingleFile(new File(PRSkyblock.INSTANCE.getDataFolder(), "player/player_home_config.yml")));
    }

    public static final ConfigProperty<Integer> MAX_HOMES = new ConfigProperty<>("max-homes");
    public static final ConfigProperty<Material> DEFAULT_ICON = new ConfigProperty<>("default-icon",
            config -> Material.valueOf(config.getString("default-icon", "RED_BED")));
}
