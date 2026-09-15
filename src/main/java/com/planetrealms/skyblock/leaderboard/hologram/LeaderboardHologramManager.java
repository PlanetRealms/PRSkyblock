package com.planetrealms.skyblock.leaderboard.hologram;

import com.google.common.reflect.TypeToken;
import com.google.gson.Gson;
import com.planetrealms.commons.data.DataSavingManager;
import com.planetrealms.commons.data.SavingDataMapManager;
import com.planetrealms.skyblock.PRSkyblock;
import org.holoeasy.pool.IHologramPool;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.io.File;
import java.util.List;
import java.util.Set;
import java.util.UUID;

public class LeaderboardHologramManager extends SavingDataMapManager<UUID, LeaderboardHologram> {
    private final IHologramPool<LeaderboardHologram> pool = PRSkyblock.INSTANCE.getHoloEasy().startPool(128, false, false);

    public LeaderboardHologramManager(@NotNull PRSkyblock plugin, @NotNull DataSavingManager dataSavingManager, @NotNull Gson gson) {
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
        Set.copyOf(this.pool.getHolograms()).forEach(hologram -> hologram.hide(this.pool));
        this.pool.getHolograms().clear();

        this.loadAction(false);
    }

    public void updateHolograms() {
        this.pool.getHolograms().forEach(LeaderboardHologram::update);
    }

    public void addHologram(@NotNull LeaderboardHologramData data) {
        final LeaderboardHologram hologram = new LeaderboardHologram(data);
        hologram.show(this.pool);
        this.add(data.id(), hologram);
    }

    public boolean removeHologram(@NotNull UUID id) {
        final LeaderboardHologram hologram = this.get(id);
        if (hologram == null) return false;

        hologram.hide(this.pool);
        this.remove(id);
        return true;
    }

    public @Nullable LeaderboardHologram getHologram(@NotNull UUID id) {
        return this.get(id);
    }

    @Override
    public @NotNull Object getSaveObject() {
        return this.getValues().stream()
                .map(LeaderboardHologram::getHologramData)
                .toList();
    }

    @Override
    @SuppressWarnings("unchecked")
    public void loadSetAction(@NotNull Object object) {
        this.clear();

        final List<LeaderboardHologramData> locations = (List<LeaderboardHologramData>) object;
        for (LeaderboardHologramData data : locations) {
            final LeaderboardHologram hologram = new LeaderboardHologram(data);
            hologram.show(this.pool);
            this.add(data.id(), hologram);
        }

        this.updateHolograms();
    }
}
