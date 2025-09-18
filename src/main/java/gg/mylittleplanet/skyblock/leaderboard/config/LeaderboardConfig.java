package gg.mylittleplanet.skyblock.leaderboard.config;

import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.toolkit.config.ConfigPropertyClass;
import gg.mylittleplanet.toolkit.config.property.ConfigItemBuilderConfigProperty;
import gg.mylittleplanet.toolkit.config.property.ConfigProperty;
import gg.mylittleplanet.toolkit.file.FileLoader;

import java.io.File;
import java.util.List;

/**
 * Configuration for leaderboards.
 * This configuration file contains settings that apply to leaderboards.
 */
public class LeaderboardConfig extends ConfigPropertyClass {

    public LeaderboardConfig() {
        super(MLPSkyblock.INSTANCE, FileLoader.loadSingleFile(MLPSkyblock.INSTANCE, new File(MLPSkyblock.INSTANCE.getDataFolder(), "leaderboards/config.yml")));
    }

    public static class Player {
        public static final ConfigProperty<List<String>> HOLOGRAM_HEADER = new ConfigProperty<>("player.hologram.header");
        public static final ConfigProperty<String> HOLOGRAM_ENTRY = new ConfigProperty<>("player.hologram.entry");
        public static final ConfigProperty<String> HOLOGRAM_NO_ENTRY = new ConfigProperty<>("player.hologram.no-entry");

        public static final ConfigItemBuilderConfigProperty GUI_ENTRY = new ConfigItemBuilderConfigProperty("player.gui.entry");
        public static final ConfigItemBuilderConfigProperty CHANGE_CURRENCY_ITEM = new ConfigItemBuilderConfigProperty("player.gui.change-currency");
    }

    public static class PlanetGlobal {
        public static final ConfigProperty<List<String>> HOLOGRAM_HEADER = new ConfigProperty<>("planet-global.hologram.header");
        public static final ConfigProperty<String> HOLOGRAM_ENTRY = new ConfigProperty<>("planet-global.hologram.entry");
        public static final ConfigProperty<String> HOLOGRAM_NO_ENTRY = new ConfigProperty<>("planet-global.hologram.no-entry");

        public static final ConfigItemBuilderConfigProperty GUI_ENTRY = new ConfigItemBuilderConfigProperty("planet-global.gui.entry");
        public static final ConfigItemBuilderConfigProperty SKILL_LEADERBOARD_ITEM = new ConfigItemBuilderConfigProperty("planet-global.gui.skill-leaderboard");
    }

    public static class PlanetSkill {
        public static final ConfigProperty<List<String>> HOLOGRAM_HEADER = new ConfigProperty<>("planet-skill.hologram.header");
        public static final ConfigProperty<String> HOLOGRAM_ENTRY = new ConfigProperty<>("planet-skill.hologram.entry");
        public static final ConfigProperty<String> HOLOGRAM_NO_ENTRY = new ConfigProperty<>("planet-skill.hologram.no-entry");

        public static final ConfigItemBuilderConfigProperty GUI_ENTRY = new ConfigItemBuilderConfigProperty("planet-skill.gui.entry");
        public static final ConfigItemBuilderConfigProperty CHANGE_SKILL_ITEM = new ConfigItemBuilderConfigProperty("planet-skill.gui.change-skill");

    }
}
