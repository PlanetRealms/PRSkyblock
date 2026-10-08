package com.planetrealms.skyblock.leaderboard.hologram;

import com.google.common.reflect.TypeToken;
import com.google.gson.Gson;
import com.planetrealms.commons.data.DataSavingManager;
import com.planetrealms.commons.data.SavingDataMapManager;
import com.planetrealms.skyblock.PRSkyblock;
import org.holoeasy.pool.IHologramPool;
import org.jetbrains.annotations.NotNull;

import java.io.File;
import java.util.List;
import java.util.Set;
import java.util.UUID;

public class LeaderboardHologramManager extends SavingDataMapManager<LeaderboardHologramData, LeaderboardHologram> {
    private final IHologramPool<LeaderboardHologram> pool =
            PRSkyblock.INSTANCE.getHoloEasy().startPool(128, true, false);

    public LeaderboardHologramManager(
            @NotNull PRSkyblock plugin,
            @NotNull DataSavingManager dataSavingManager,
            @NotNull Gson gson
    ) {
        super(
                plugin.getFileLoader(),
                dataSavingManager,
                gson,
                new File(plugin.getDataFolder(), "leaderboards/hologram_locations.json"),
                new TypeToken<List<LeaderboardHologramData>>() {
                }.getType(),
                false
        );
    }

    public void reload() {
        Set.copyOf(this.pool.getHolograms())
                .forEach(hologram -> hologram.hide(this.pool));
        this.pool.getHolograms().clear();
        this.clear();

        this.loadAction(false);
    }

    public boolean addHologram(@NotNull LeaderboardHologramData data) {
        final String viewName = PRSkyblock.INSTANCE
                .getLeaderboardManager()
                .resolveLeaderboardViewName(data.leaderboardType());

        if (viewName == null)
            return false;

        final LeaderboardHologramData normalizedData = viewName.equals(data.leaderboardType())
                ? data
                : new LeaderboardHologramData(data.locationData(), viewName);

        if (this.get(normalizedData) != null)
            return false;

        final LeaderboardHologram hologram = new LeaderboardHologram(normalizedData);
        hologram.displayLines();
        hologram.show(this.pool);

        return super.add(normalizedData, hologram);
    }

    public void updateHolograms() {
        this.pool.getHolograms().forEach(LeaderboardHologram::update);
    }

    public void clearPageState(@NotNull UUID playerId) {
        this.pool.getHolograms().forEach(hologram -> hologram.clearPage(playerId));
    }

    @Override
    public @NotNull Object getSaveObject() {
        return this.getKeys();
    }

    @Override
    @SuppressWarnings("unchecked")
    public void loadSetAction(@NotNull Object object) {
        this.clear();

        final List<LeaderboardHologramData> locations = (List<LeaderboardHologramData>) object;
        locations.forEach(this::addHologram);
    }
}
