package com.planetrealms.skyblock.leaderboard.config;

import com.planetrealms.skyblock.PRSkyblock;
import com.planetrealms.toolkit.config.ConfigPropertyClass;
import com.planetrealms.toolkit.config.property.ConfigProperty;

import java.io.File;
import java.util.List;

/**
 * Configuration for leaderboards.
 * This configuration file contains settings that apply to leaderboards.
 */
public class LeaderboardConfig extends ConfigPropertyClass {

    public LeaderboardConfig() {
        super(PRSkyblock.INSTANCE, PRSkyblock.INSTANCE.getFileLoader().loadSingleFile(new File(PRSkyblock.INSTANCE.getDataFolder(), "leaderboards/config.yml")));
    }

    public static class Planet {
        public static final ConfigProperty<Integer> HOLOGRAM_PAGE_DURATION_SECONDS = new ConfigProperty<>("planet.hologram.page-duration-seconds");
        public static final ConfigProperty<String> HOLOGRAM_PAGE_TITLE = new ConfigProperty<>("planet.hologram.page-title");
        public static final ConfigProperty<String> HOLOGRAM_NEXT_PAGE = new ConfigProperty<>("planet.hologram.next-page");
    }

    public static class PlayerPlaytime {
        public static final ConfigProperty<List<String>> HOLOGRAM_HEADER = new ConfigProperty<>("player-playtime.hologram.header");
        public static final ConfigProperty<String> HOLOGRAM_ENTRY = new ConfigProperty<>("player-playtime.hologram.entry");
        public static final ConfigProperty<String> HOLOGRAM_NO_ENTRY = new ConfigProperty<>("player-playtime.hologram.no-entry");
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
