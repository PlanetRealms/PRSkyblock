package com.planetrealms.skyblock.leaderboard.config;

import com.google.gson.Gson;
import com.planetrealms.commons.data.DataSavingManager;
import com.planetrealms.commons.data.SavingDataMapManager;
import com.planetrealms.skyblock.PRSkyblock;
import org.jetbrains.annotations.NotNullByDefault;

import java.io.File;
import java.util.Arrays;
import java.util.Comparator;
import java.util.Map;
import java.util.stream.Collectors;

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
    public Object getSaveObject() {
        return this.getValues().stream()
                .sorted(Comparator.comparing(LeaderboardHologramConfig::id, String.CASE_INSENSITIVE_ORDER))
                .toArray(LeaderboardHologramConfig[]::new);
    }

    @Override
    public void loadSetAction(Object object) {
        final LeaderboardHologramConfig[] configs = (LeaderboardHologramConfig[]) object;
        this.set(Arrays.stream(configs)
                .map(config -> Map.entry(config.id().toLowerCase(), config))
                .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue))
        );
    }
}
