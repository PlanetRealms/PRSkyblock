package com.planetrealms.skyblock.player.vault.config;

import com.planetrealms.skyblock.PRSkyblock;
import com.planetrealms.toolkit.builder.ConfigItemBuilder;
import com.planetrealms.toolkit.config.ConfigPropertyClass;
import com.planetrealms.toolkit.config.property.ConfigProperty;
import org.bukkit.configuration.ConfigurationSection;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

public class PlayerVaultConfig extends ConfigPropertyClass {

    public PlayerVaultConfig() {
        super(PRSkyblock.INSTANCE, PRSkyblock.INSTANCE.getFileLoader().loadSingleFile(new File(PRSkyblock.INSTANCE.getDataFolder(), "player/player_vault_config.yml")));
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
