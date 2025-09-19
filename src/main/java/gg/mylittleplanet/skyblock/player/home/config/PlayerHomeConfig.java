package gg.mylittleplanet.skyblock.player.home.config;

import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.toolkit.builder.ConfigItemBuilder;
import gg.mylittleplanet.toolkit.config.ConfigPropertyClass;
import gg.mylittleplanet.toolkit.config.property.ConfigProperty;
import gg.mylittleplanet.toolkit.file.FileLoader;
import org.bukkit.configuration.ConfigurationSection;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

public class PlayerHomeConfig extends ConfigPropertyClass {
    public static PlayerHomeConfig INSTANCE;

    public PlayerHomeConfig() {
        super(MLPSkyblock.INSTANCE, FileLoader.loadSingleFile(MLPSkyblock.INSTANCE, new File(MLPSkyblock.INSTANCE.getDataFolder(), "player/home/player_home_config.yml")));
        INSTANCE = this;
    }

    public static final ConfigProperty<Integer> MAX_HOMES = new ConfigProperty<>("max-homes");

    public static class IconPickerGUI {
        public static final ConfigProperty<String> TITLE = new ConfigProperty<>("pick-icon-gui.title");
        public static final ConfigProperty<List<ConfigItemBuilder>> ICONS = new ConfigProperty<>("pick-icon-gui.icons", config -> {
            final List<ConfigItemBuilder> icons = new ArrayList<>();
            for (String i : config.getConfigurationSection("pick-icon-gui.icons").getKeys(false)) {
                final ConfigurationSection icon = config.getConfigurationSection("pick-icon-gui.icons." + i);
                final ConfigItemBuilder itemBuilder = new ConfigItemBuilder(icon);
                icons.add(itemBuilder);
            }
            return icons;
        });
    }
}
