package com.planetrealms.skyblock.leaderboard.config;

import com.google.gson.Gson;
import com.planetrealms.commons.data.DataSavingManager;
import com.planetrealms.commons.data.SavingDataMapManager;
import com.planetrealms.skyblock.PRSkyblock;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.NotNullByDefault;

import java.io.File;
import java.util.Arrays;
import java.util.Comparator;
import java.util.Locale;

@NotNullByDefault
public class LeaderboardHologramConfigManager extends SavingDataMapManager<String, LeaderboardHologramConfig> {

    public LeaderboardHologramConfigManager(PRSkyblock plugin, DataSavingManager dataSavingManager, Gson gson) {
        super(
                plugin.getFileLoader(),
                dataSavingManager,
                gson.newBuilder().setPrettyPrinting().create(),
                new File(plugin.getDataFolder(), "leaderboards/holograms.json"),
                LeaderboardHologramConfig[].class,
                false
        );
    }

    @Override
    public @NotNull Object getSaveObject() {
        return this.getValues().stream()
                .sorted(Comparator.comparing(LeaderboardHologramConfig::id, String.CASE_INSENSITIVE_ORDER))
                .toArray(LeaderboardHologramConfig[]::new);
    }

    @Override
    public void loadSetAction(Object object) {
        this.clear();
        Arrays.stream((LeaderboardHologramConfig[]) object).forEach(config -> {
            if (config == null || config.id() == null || !config.id().matches("[a-zA-Z0-9_-]{1,48}")
                    || config.pages() == null || config.pages().isEmpty() || config.pages().stream().anyMatch(page -> page == null || page.isBlank())
                    || config.lines() == null || config.lines().contains(null) || config.entry() == null || config.noEntry() == null
                    || config.personalEntry() == null || config.personalUnranked() == null
                    || config.lineSpacing() <= 0 || (config.pages().size() > 1 && config.clickWidth() <= 0))
                throw new IllegalArgumentException("Invalid leaderboard hologram config: " + config);

            final String id = config.id().toLowerCase(Locale.ROOT);
            if (this.has(id))
                throw new IllegalArgumentException("Duplicate leaderboard hologram config ID: " + config.id());

            this.add(id, config);
        });
    }
}
