package gg.mylittleplanet.skyblock.player.vault.config;

import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.toolkit.config.ConfigPropertyClass;
import gg.mylittleplanet.toolkit.config.property.ConfigProperty;
import gg.mylittleplanet.toolkit.file.FileLoader;

import java.io.File;

public class PlayerVaultConfig extends ConfigPropertyClass {
    public static PlayerVaultConfig INSTANCE;

    public PlayerVaultConfig() {
        super(MLPSkyblock.INSTANCE, FileLoader.loadSingleFile(MLPSkyblock.INSTANCE, new File(MLPSkyblock.INSTANCE.getDataFolder(), "player/vault/player_vault_config.yml")));
        INSTANCE = this;
    }

    public static class GUI {
        public static final ConfigProperty<String> TITLE = new ConfigProperty<>("gui.title");
    }
}
