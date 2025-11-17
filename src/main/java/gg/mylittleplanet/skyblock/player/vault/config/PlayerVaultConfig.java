package gg.mylittleplanet.skyblock.player.vault.config;

import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.toolkit.builder.ConfigItemBuilder;
import gg.mylittleplanet.toolkit.config.ConfigPropertyClass;
import gg.mylittleplanet.toolkit.config.property.ConfigProperty;
import org.bukkit.configuration.ConfigurationSection;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

public class PlayerVaultConfig extends ConfigPropertyClass {

    public PlayerVaultConfig() {
        super(MLPSkyblock.INSTANCE, MLPSkyblock.INSTANCE.getFileLoader().loadSingleFile(new File(MLPSkyblock.INSTANCE.getDataFolder(), "player/player_vault_config.yml")));
    }

    public static class GUI {
        public static final ConfigProperty<String> TITLE = new ConfigProperty<>("gui.title");
    }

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
