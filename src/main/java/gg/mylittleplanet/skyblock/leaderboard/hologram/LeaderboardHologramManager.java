package gg.mylittleplanet.skyblock.leaderboard.hologram;

import com.google.common.reflect.TypeToken;
import com.google.gson.Gson;
import gg.mylittleplanet.commons.data.DataSavingManager;
import gg.mylittleplanet.commons.data.SavingDataMapManager;
import gg.mylittleplanet.skyblock.MLPSkyblock;
import lombok.Getter;
import org.holoeasy.pool.IHologramPool;
import org.jetbrains.annotations.NotNull;

import java.io.File;
import java.util.List;
import java.util.Set;

public class LeaderboardHologramManager extends SavingDataMapManager<LeaderboardHologramData, LeaderboardHologram> {
    @Getter
    private final LeaderboardHologramLinesManager linesManager = new LeaderboardHologramLinesManager();
    private final IHologramPool<LeaderboardHologram> pool = MLPSkyblock.INSTANCE.getHoloEasy().startPool(128, false);

    public LeaderboardHologramManager(@NotNull MLPSkyblock plugin, @NotNull DataSavingManager dataSavingManager, @NotNull Gson gson) {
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

    /**
     * Reloads all holograms from config.
     */
    public void reload() {
        Set.copyOf(this.pool.getHolograms()).forEach(hologram -> hologram.hide(this.pool));
        this.pool.getHolograms().clear();

        this.linesManager.refresh();
        this.loadAction(false);
    }

    /**
     * Updates all loaded holograms.
     */
    public void updateHolograms() {
        this.linesManager.refresh();
        this.pool.getHolograms().forEach(LeaderboardHologram::update);
    }

    @Override
    public boolean add(@NotNull LeaderboardHologramData key, @NotNull LeaderboardHologram value) {
        value.show(this.pool);
        return super.add(key, value);
    }

    @Override
    public @NotNull Object getSaveObject() {
        return this.getKeys();
    }

    @Override
    public void loadSetAction(@NotNull Object object) {
        this.updateHolograms();

        this.clear();

        final List<LeaderboardHologramData> locations = ((List<LeaderboardHologramData>) object);
        locations.stream()
                .map(LeaderboardHologram::new)
                .forEach(hologram -> this.add(hologram.getHologramData(), hologram));
    }
}
