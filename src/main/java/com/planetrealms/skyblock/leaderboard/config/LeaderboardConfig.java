package com.planetrealms.skyblock.leaderboard.config;

import com.planetrealms.skyblock.leaderboard.hologram.LeaderboardHologramType;
import com.planetrealms.toolkit.config.ConfigPropertyClass;
import com.planetrealms.toolkit.config.property.ConfigProperty;
import org.jetbrains.annotations.NotNullByDefault;

import java.io.File;
import org.bukkit.configuration.Configuration;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@NotNullByDefault
public class LeaderboardConfig extends ConfigPropertyClass {

    public LeaderboardConfig() {
        super(INSTANCE, INSTANCE.getFileLoader().loadSingleFile(new File(INSTANCE.getDataFolder(), "leaderboards/config.yml")));
    }

    public static final ConfigProperty<Integer> REFRESH_INTERVAL_SECONDS = new ConfigProperty<>("refresh-interval-seconds");

    public static class Planet {
        public static final ConfigProperty<List<String>> PAGES = new ConfigProperty<>("planet.pages");
        public static final ConfigProperty<Map<String, String>> PAGE_NAMES = new ConfigProperty<>("planet.page-names", config -> parsePageNames(config, "planet.page-names"));
        public static final ConfigProperty<List<String>> LINES = new ConfigProperty<>("planet.lines");
        public static final ConfigProperty<String> ENTRY = new ConfigProperty<>("planet.entry");
        public static final ConfigProperty<String> NO_ENTRY = new ConfigProperty<>("planet.no-entry");
        public static final ConfigProperty<String> PERSONAL_ENTRY = new ConfigProperty<>("planet.personal-entry");
        public static final ConfigProperty<String> PERSONAL_UNRANKED = new ConfigProperty<>("planet.personal-unranked");
        public static final ConfigProperty<Double> LINE_SPACING = new ConfigProperty<>("planet.line-spacing");
        public static final ConfigProperty<Double> CLICK_WIDTH = new ConfigProperty<>("planet.click-width");
    }

    public static class PlayerMoney {
        public static final ConfigProperty<List<String>> PAGES = new ConfigProperty<>("player-money.pages");
        public static final ConfigProperty<Map<String, String>> PAGE_NAMES = new ConfigProperty<>("player-money.page-names", config -> parsePageNames(config, "player-money.page-names"));
        public static final ConfigProperty<List<String>> LINES = new ConfigProperty<>("player-money.lines");
        public static final ConfigProperty<String> ENTRY = new ConfigProperty<>("player-money.entry");
        public static final ConfigProperty<String> NO_ENTRY = new ConfigProperty<>("player-money.no-entry");
        public static final ConfigProperty<String> PERSONAL_ENTRY = new ConfigProperty<>("player-money.personal-entry");
        public static final ConfigProperty<String> PERSONAL_UNRANKED = new ConfigProperty<>("player-money.personal-unranked");
        public static final ConfigProperty<Double> LINE_SPACING = new ConfigProperty<>("player-money.line-spacing");
        public static final ConfigProperty<Double> CLICK_WIDTH = new ConfigProperty<>("player-money.click-width");
    }

    public static class PlayerPlaytime {
        public static final ConfigProperty<List<String>> PAGES = new ConfigProperty<>("player-playtime.pages");
        public static final ConfigProperty<Map<String, String>> PAGE_NAMES = new ConfigProperty<>("player-playtime.page-names", config -> parsePageNames(config, "player-playtime.page-names"));
        public static final ConfigProperty<List<String>> LINES = new ConfigProperty<>("player-playtime.lines");
        public static final ConfigProperty<String> ENTRY = new ConfigProperty<>("player-playtime.entry");
        public static final ConfigProperty<String> NO_ENTRY = new ConfigProperty<>("player-playtime.no-entry");
        public static final ConfigProperty<String> PERSONAL_ENTRY = new ConfigProperty<>("player-playtime.personal-entry");
        public static final ConfigProperty<String> PERSONAL_UNRANKED = new ConfigProperty<>("player-playtime.personal-unranked");
        public static final ConfigProperty<Double> LINE_SPACING = new ConfigProperty<>("player-playtime.line-spacing");
        public static final ConfigProperty<Double> CLICK_WIDTH = new ConfigProperty<>("player-playtime.click-width");
    }

    public static LeaderboardHologramConfig getHologram(LeaderboardHologramType type) {
        return switch (type) {
            case PLANET -> new LeaderboardHologramConfig(
                    Planet.PAGES.get(),
                    Planet.PAGE_NAMES.get(),
                    Planet.LINES.get(), 
                    Planet.ENTRY.get(), 
                    Planet.NO_ENTRY.get(),
                    Planet.PERSONAL_ENTRY.get(),
                    Planet.PERSONAL_UNRANKED.get(),
                    Planet.LINE_SPACING.get(),
                    Planet.CLICK_WIDTH.get()
            );
            case PLAYER_MONEY -> new LeaderboardHologramConfig(
                    PlayerMoney.PAGES.get(),
                    PlayerMoney.PAGE_NAMES.get(),
                    PlayerMoney.LINES.get(), 
                    PlayerMoney.ENTRY.get(), 
                    PlayerMoney.NO_ENTRY.get(),
                    PlayerMoney.PERSONAL_ENTRY.get(),
                    PlayerMoney.PERSONAL_UNRANKED.get(),
                    PlayerMoney.LINE_SPACING.get(),
                    PlayerMoney.CLICK_WIDTH.get()
            );
            case PLAYER_PLAYTIME -> new LeaderboardHologramConfig(
                    PlayerPlaytime.PAGES.get(),
                    PlayerPlaytime.PAGE_NAMES.get(),
                    PlayerPlaytime.LINES.get(), 
                    PlayerPlaytime.ENTRY.get(), 
                    PlayerPlaytime.NO_ENTRY.get(),
                    PlayerPlaytime.PERSONAL_ENTRY.get(), 
                    PlayerPlaytime.PERSONAL_UNRANKED.get(),
                    PlayerPlaytime.LINE_SPACING.get(),
                    PlayerPlaytime.CLICK_WIDTH.get()
            );
        };
    }
    private static Map<String, String> parsePageNames(Configuration config, String path) {
        final var section = config.getConfigurationSection(path);
        if (section == null) return Map.of();

        final Map<String, String> names = new HashMap<>();
        for (String key : section.getKeys(false)) {
            final String name = section.getString(key);
            if (name == null)
                throw new IllegalStateException("Invalid leaderboard page name: " + path + "." + key);

            names.put(key, name);
        }
        return Map.copyOf(names);
    }

}
