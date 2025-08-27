package gg.mylittleplanet.skyblock.leaderboard.config;

import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.toolkit.builder.ConfigItemBuilder;
import gg.mylittleplanet.toolkit.config.ConfigProperty;
import gg.mylittleplanet.toolkit.config.ConfigPropertyClass;
import gg.mylittleplanet.toolkit.file.FileLoader;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.util.List;

/**
 * Configuration for leaderboards.
 * This configuration file contains settings that apply to leaderboards.
 */
@ConfigPropertyClass
public class LeaderboardConfig {
    public static final YamlConfiguration CONFIG_FILE;

    static {
        final File file = FileLoader.loadSingleFile(MLPSkyblock.INSTANCE, new File(MLPSkyblock.INSTANCE.getDataFolder(), "leaderboards/config.yml"));
        CONFIG_FILE = YamlConfiguration.loadConfiguration(file);
    }

    public static class Player {
        public static final ConfigProperty<List<String>> HOLOGRAM_HEADER = new ConfigProperty<>(CONFIG_FILE, "player.hologram.header");
        public static final ConfigProperty<String> HOLOGRAM_ENTRY = new ConfigProperty<>(CONFIG_FILE, "player.hologram.entry");
        public static final ConfigProperty<String> HOLOGRAM_NO_ENTRY = new ConfigProperty<>(CONFIG_FILE, "player.hologram.no-entry");

        public static final ConfigItemBuilder GUI_ENTRY = new ConfigItemBuilder(CONFIG_FILE.getConfigurationSection("player.gui.entry"));
        public static final ConfigItemBuilder CHANGE_CURRENCY_ITEM = new ConfigItemBuilder(CONFIG_FILE.getConfigurationSection("player.gui.change-currency"));
    }

    public static class PlanetGlobal {
        public static final ConfigProperty<List<String>> HOLOGRAM_HEADER = new ConfigProperty<>(CONFIG_FILE, "planet-global.hologram.header");
        public static final ConfigProperty<String> HOLOGRAM_ENTRY = new ConfigProperty<>(CONFIG_FILE, "planet-global.hologram.entry");
        public static final ConfigProperty<String> HOLOGRAM_NO_ENTRY = new ConfigProperty<>(CONFIG_FILE, "planet-global.hologram.no-entry");

        public static final ConfigItemBuilder GUI_ENTRY = new ConfigItemBuilder(CONFIG_FILE.getConfigurationSection("planet-global.gui.entry"));
        public static final ConfigItemBuilder SKILL_LEADERBOARD_ITEM = new ConfigItemBuilder(CONFIG_FILE.getConfigurationSection("planet-global.gui.skill-leaderboard"));
    }

    public static class PlanetSkill {
        public static final ConfigProperty<List<String>> HOLOGRAM_HEADER = new ConfigProperty<>(CONFIG_FILE, "planet-skill.hologram.header");
        public static final ConfigProperty<String> HOLOGRAM_ENTRY = new ConfigProperty<>(CONFIG_FILE, "planet-skill.hologram.entry");
        public static final ConfigProperty<String> HOLOGRAM_NO_ENTRY = new ConfigProperty<>(CONFIG_FILE, "planet-skill.hologram.no-entry");

        public static final ConfigItemBuilder GUI_ENTRY = new ConfigItemBuilder(CONFIG_FILE.getConfigurationSection("planet-skill.gui.entry"));
        public static final ConfigItemBuilder CHANGE_SKILL_ITEM = new ConfigItemBuilder(CONFIG_FILE.getConfigurationSection("planet-skill.gui.change-skill"));

    }
}
