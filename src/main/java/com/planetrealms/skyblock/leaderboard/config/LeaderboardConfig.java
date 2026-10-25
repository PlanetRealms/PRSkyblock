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
        public static final ConfigProperty<String> HOLOGRAM_PAGE_TITLE = new ConfigProperty<>("planet.hologram.page-title");
        public static final ConfigProperty<String> HOLOGRAM_CLICK_HINT = new ConfigProperty<>("planet.hologram.click-hint");
        public static final ConfigProperty<List<String>> HOLOGRAM_LAYOUT = new ConfigProperty<>("planet.hologram.layout");
        public static final ConfigProperty<Integer> HOLOGRAM_ENTRIES_COUNT = new ConfigProperty<>("planet.hologram.entries-count");
        public static final ConfigProperty<Double> HOLOGRAM_LINE_SPACING = new ConfigProperty<>("planet.hologram.line-spacing");
        public static final ConfigProperty<Double> HOLOGRAM_CLICK_WIDTH = new ConfigProperty<>("planet.hologram.click-width");
        public static final ConfigProperty<String> HOLOGRAM_PERSONAL_ENTRY = new ConfigProperty<>("planet.hologram.personal-entry");
        public static final ConfigProperty<String> HOLOGRAM_PERSONAL_UNRANKED = new ConfigProperty<>("planet.hologram.personal-unranked");
    }

    public static class PlayerPlaytime {
        public static final ConfigProperty<List<String>> HOLOGRAM_LAYOUT = new ConfigProperty<>("player-playtime.hologram.layout");
        public static final ConfigProperty<Integer> HOLOGRAM_ENTRIES_COUNT = new ConfigProperty<>("player-playtime.hologram.entries-count");
        public static final ConfigProperty<Double> HOLOGRAM_LINE_SPACING = new ConfigProperty<>("player-playtime.hologram.line-spacing");
        public static final ConfigProperty<String> HOLOGRAM_PERSONAL_ENTRY = new ConfigProperty<>("player-playtime.hologram.personal-entry");
        public static final ConfigProperty<String> HOLOGRAM_PERSONAL_UNRANKED = new ConfigProperty<>("player-playtime.hologram.personal-unranked");
        public static final ConfigProperty<List<String>> HOLOGRAM_HEADER = new ConfigProperty<>("player-playtime.hologram.header");
        public static final ConfigProperty<String> HOLOGRAM_ENTRY = new ConfigProperty<>("player-playtime.hologram.entry");
        public static final ConfigProperty<String> HOLOGRAM_NO_ENTRY = new ConfigProperty<>("player-playtime.hologram.no-entry");
    }

    public static class Player {
        public static final ConfigProperty<List<String>> HOLOGRAM_LAYOUT = new ConfigProperty<>("player.hologram.layout");
        public static final ConfigProperty<Integer> HOLOGRAM_ENTRIES_COUNT = new ConfigProperty<>("player.hologram.entries-count");
        public static final ConfigProperty<Double> HOLOGRAM_LINE_SPACING = new ConfigProperty<>("player.hologram.line-spacing");
        public static final ConfigProperty<String> HOLOGRAM_PERSONAL_ENTRY = new ConfigProperty<>("player.hologram.personal-entry");
        public static final ConfigProperty<String> HOLOGRAM_PERSONAL_UNRANKED = new ConfigProperty<>("player.hologram.personal-unranked");
        public static final ConfigProperty<List<String>> HOLOGRAM_HEADER = new ConfigProperty<>("player.hologram.header");
        public static final ConfigProperty<String> HOLOGRAM_ENTRY = new ConfigProperty<>("player.hologram.entry");
        public static final ConfigProperty<String> HOLOGRAM_NO_ENTRY = new ConfigProperty<>("player.hologram.no-entry");
    }

    public static class Custom {
        public static final ConfigProperty<List<String>> HOLOGRAM_LAYOUT = new ConfigProperty<>("custom.hologram.layout");
        public static final ConfigProperty<Integer> HOLOGRAM_ENTRIES_COUNT = new ConfigProperty<>("custom.hologram.entries-count");
        public static final ConfigProperty<Double> HOLOGRAM_LINE_SPACING = new ConfigProperty<>("custom.hologram.line-spacing");
        public static final ConfigProperty<String> HOLOGRAM_PERSONAL_ENTRY = new ConfigProperty<>("custom.hologram.personal-entry");
        public static final ConfigProperty<String> HOLOGRAM_PERSONAL_UNRANKED = new ConfigProperty<>("custom.hologram.personal-unranked");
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
