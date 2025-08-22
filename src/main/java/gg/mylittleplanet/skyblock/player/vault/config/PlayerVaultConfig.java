package gg.mylittleplanet.skyblock.player.vault.config;

import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.toolkit.config.ConfigProperty;
import gg.mylittleplanet.toolkit.config.ConfigPropertyClass;
import gg.mylittleplanet.toolkit.file.FileLoader;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;

@ConfigPropertyClass
public class PlayerVaultConfig {
    public static final YamlConfiguration CONFIG_FILE;

    static {
        final File file = FileLoader.loadSingleFile(MLPSkyblock.INSTANCE, new File(MLPSkyblock.INSTANCE.getDataFolder(), "player/vault/player_vault_config.yml"));
        CONFIG_FILE = YamlConfiguration.loadConfiguration(file);
    }

    public static class GUI {
        public static final ConfigProperty<String> TITLE = new ConfigProperty<>(CONFIG_FILE, "gui.title");
    }
}
