package com.planetrealms.skyblock.leaderboard.config;

import com.planetrealms.skyblock.PRSkyblock;
import com.planetrealms.skyblock.leaderboard.hologram.LeaderboardHologramType;
import com.planetrealms.toolkit.config.ConfigPropertyClass;
import com.planetrealms.toolkit.config.property.ConfigProperty;
import org.jetbrains.annotations.NotNull;

import java.io.File;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class LeaderboardConfig extends ConfigPropertyClass {

    public LeaderboardConfig() {
        super(PRSkyblock.INSTANCE, PRSkyblock.INSTANCE.getFileLoader().loadSingleFile(new File(PRSkyblock.INSTANCE.getDataFolder(), "leaderboards/config.yml")));
    }

    public static class Planet {
        public static final ConfigProperty<List<String>> LINES = new ConfigProperty<>("planet.lines");
        public static final ConfigProperty<Map<String, String>> PAGE_NAMES = new ConfigProperty<>("planet.page-names", config -> {
            final var section = config.getConfigurationSection("planet.page-names");
            if (section == null)
                throw new IllegalStateException("No planet leaderboard page names configured");

            final Map<String, String> names = new HashMap<>();
            for (String key : section.getKeys(false)) {
                final String name = section.getString(key);
                if (name == null)
                    throw new IllegalStateException("Invalid planet leaderboard page name: " + key);

                names.put(key, name);
            }
            return Map.copyOf(names);
        });
        public static final ConfigProperty<String> ENTRY = new ConfigProperty<>("planet.entry");
        public static final ConfigProperty<String> NO_ENTRY = new ConfigProperty<>("planet.no-entry");
        public static final ConfigProperty<String> PERSONAL_ENTRY = new ConfigProperty<>("planet.personal-entry");
        public static final ConfigProperty<String> PERSONAL_UNRANKED = new ConfigProperty<>("planet.personal-unranked");
        public static final ConfigProperty<Double> LINE_SPACING = new ConfigProperty<>("planet.line-spacing");
        public static final ConfigProperty<Double> CLICK_WIDTH = new ConfigProperty<>("planet.click-width");
    }

    public static class PlayerMoney {
        public static final ConfigProperty<List<String>> LINES = new ConfigProperty<>("player-money.lines");
        public static final ConfigProperty<String> ENTRY = new ConfigProperty<>("player-money.entry");
        public static final ConfigProperty<String> NO_ENTRY = new ConfigProperty<>("player-money.no-entry");
        public static final ConfigProperty<String> PERSONAL_ENTRY = new ConfigProperty<>("player-money.personal-entry");
        public static final ConfigProperty<String> PERSONAL_UNRANKED = new ConfigProperty<>("player-money.personal-unranked");
        public static final ConfigProperty<Double> LINE_SPACING = new ConfigProperty<>("player-money.line-spacing");
    }

    public static class PlayerPlaytime {
        public static final ConfigProperty<List<String>> LINES = new ConfigProperty<>("player-playtime.lines");
        public static final ConfigProperty<String> ENTRY = new ConfigProperty<>("player-playtime.entry");
        public static final ConfigProperty<String> NO_ENTRY = new ConfigProperty<>("player-playtime.no-entry");
        public static final ConfigProperty<String> PERSONAL_ENTRY = new ConfigProperty<>("player-playtime.personal-entry");
        public static final ConfigProperty<String> PERSONAL_UNRANKED = new ConfigProperty<>("player-playtime.personal-unranked");
        public static final ConfigProperty<Double> LINE_SPACING = new ConfigProperty<>("player-playtime.line-spacing");
    }

    public record Hologram(
            @NotNull List<String> lines,
            @NotNull String entry,
            @NotNull String noEntry,
            @NotNull String personalEntry,
            @NotNull String personalUnranked,
            double lineSpacing,
            double clickWidth
    ) {
        private static final Pattern RANK_PLACEHOLDER = Pattern.compile("<(?:top|name|value)_([1-9][0-9]{0,2})>");

        public int getMaxRank() {
            int maxRank = 0;
            for (String line : this.lines) {
                final Matcher matcher = RANK_PLACEHOLDER.matcher(line);
                while (matcher.find())
                    maxRank = Math.max(maxRank, Math.min(Integer.parseInt(matcher.group(1)), 100));
            }
            return maxRank;
        }
    }

    public static @NotNull Hologram getHologram(@NotNull LeaderboardHologramType type) {
        return switch (type) {
            case PLANET -> new Hologram(
                    Planet.LINES.get(), Planet.ENTRY.get(), Planet.NO_ENTRY.get(),
                    Planet.PERSONAL_ENTRY.get(), Planet.PERSONAL_UNRANKED.get(),
                    Planet.LINE_SPACING.get(), Planet.CLICK_WIDTH.get()
            );
            case PLAYER_MONEY -> new Hologram(
                    PlayerMoney.LINES.get(), PlayerMoney.ENTRY.get(), PlayerMoney.NO_ENTRY.get(),
                    PlayerMoney.PERSONAL_ENTRY.get(), PlayerMoney.PERSONAL_UNRANKED.get(),
                    PlayerMoney.LINE_SPACING.get(), 0.0
            );
            case PLAYER_PLAYTIME -> new Hologram(
                    PlayerPlaytime.LINES.get(), PlayerPlaytime.ENTRY.get(), PlayerPlaytime.NO_ENTRY.get(),
                    PlayerPlaytime.PERSONAL_ENTRY.get(), PlayerPlaytime.PERSONAL_UNRANKED.get(),
                    PlayerPlaytime.LINE_SPACING.get(), 0.0
            );
        };
    }
}
