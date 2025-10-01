package gg.mylittleplanet.skyblock.leaderboard.config;

import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.toolkit.config.ConfigPropertyClass;
import gg.mylittleplanet.toolkit.config.property.ConfigProperty;

import java.io.File;
import java.util.List;

/**
 * Configuration for leaderboards.
 * This configuration file contains settings that apply to leaderboards.
 */
public class LeaderboardConfig extends ConfigPropertyClass {

    public LeaderboardConfig() {
        super(MLPSkyblock.INSTANCE, MLPSkyblock.INSTANCE.getFileLoader().loadSingleFile(new File(MLPSkyblock.INSTANCE.getDataFolder(), "leaderboards/config.yml")));
    }

    public static class Player {
        public static final ConfigProperty<List<String>> HOLOGRAM_HEADER = new ConfigProperty<>("player.hologram.header");
        public static final ConfigProperty<String> HOLOGRAM_ENTRY = new ConfigProperty<>("player.hologram.entry");
        public static final ConfigProperty<String> HOLOGRAM_NO_ENTRY = new ConfigProperty<>("player.hologram.no-entry");
    }

    public static class PlanetGlobal {
        public static final ConfigProperty<List<String>> HOLOGRAM_HEADER = new ConfigProperty<>("planet-global.hologram.header");
        public static final ConfigProperty<String> HOLOGRAM_ENTRY = new ConfigProperty<>("planet-global.hologram.entry");
        public static final ConfigProperty<String> HOLOGRAM_NO_ENTRY = new ConfigProperty<>("planet-global.hologram.no-entry");
    }

    public static class PlanetSkill {
        public static final ConfigProperty<List<String>> HOLOGRAM_HEADER = new ConfigProperty<>("planet-skill.hologram.header");
        public static final ConfigProperty<String> HOLOGRAM_ENTRY = new ConfigProperty<>("planet-skill.hologram.entry");
        public static final ConfigProperty<String> HOLOGRAM_NO_ENTRY = new ConfigProperty<>("planet-skill.hologram.no-entry");
    }
}
