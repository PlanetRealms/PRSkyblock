package com.planetrealms.skyblock.leaderboard.hologram;

import com.google.common.reflect.TypeToken;
import com.google.gson.Gson;
import com.planetrealms.commons.data.DataSavingManager;
import com.planetrealms.commons.data.SavingDataMapManager;
import com.planetrealms.skyblock.PRSkyblock;
import com.planetrealms.skyblock.leaderboard.config.LeaderboardConfig;
import com.planetrealms.toolkit.task.Tasks;
import lombok.Getter;
import org.bukkit.Bukkit;
import org.bukkit.scheduler.BukkitTask;
import org.holoeasy.pool.IHologramPool;
import org.jetbrains.annotations.NotNull;

import java.io.File;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

public class LeaderboardHologramManager extends SavingDataMapManager<LeaderboardHologramData, LeaderboardHologram> {
    @Getter
    private final LeaderboardHologramLinesManager linesManager = new LeaderboardHologramLinesManager();
    private final IHologramPool<LeaderboardHologram> pool = PRSkyblock.INSTANCE.getHoloEasy().startPool(128, false, false);
    private final Set<String> dirtyLeaderboards = ConcurrentHashMap.newKeySet();

    @Getter
    private volatile int planetPage = 0;
    private int elapsedPageSeconds = 0;
    private BukkitTask refreshTask;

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
        this.loadAction(false);
    }

    public void markDirty(@NotNull String leaderboardType) {
        this.dirtyLeaderboards.add(leaderboardType);
    }

    public void markAllDirty() {
        this.dirtyLeaderboards.addAll(INSTANCE.getLeaderboardManager().getLeaderboardNames());
    }

    @Override
    public boolean add(@NotNull LeaderboardHologramData key, @NotNull LeaderboardHologram value) {
        // A newly created hologram may be the first one on this server. In that case
        // loadSetAction() was never called and the line cache is still empty.
        // Always build the lines before displayLines(), which allocates hologram lines.
        for (String leaderboardName : value.getPages()) {
            if (INSTANCE.getLeaderboardManager().getLeaderboard(leaderboardName) == null)
                return false;
        }

        for (String leaderboardName : value.getPages())
            this.linesManager.refresh(leaderboardName);

        if (!super.add(key, value))
            return false;

        value.displayLines();
        value.show(this.pool);
        this.startRefreshTask();
        return true;
    }

    private void startRefreshTask() {
        if (this.refreshTask == null || this.refreshTask.isCancelled())
            this.refreshTask = Bukkit.getScheduler().runTaskTimer(INSTANCE, this::tick, 20L, 20L);
    }

    @Override
    public @NotNull Object getSaveObject() {
        return this.getKeys();
    }

    @Override
    public void loadSetAction(@NotNull Object object) {
        final List<LeaderboardHologramData> locations = (List<LeaderboardHologramData>) object;

        // Location files are loaded asynchronously; hologram entities and their tick task belong on the main thread.
        INSTANCE.getTaskScheduler().schedule(Tasks.sync(INSTANCE, ctx -> {
            Set.copyOf(this.pool.getHolograms()).forEach(hologram -> hologram.hide(this.pool));
            this.pool.getHolograms().clear();
            this.clear();

            this.linesManager.refresh();
            this.planetPage = 0;
            this.elapsedPageSeconds = 0;

            for (LeaderboardHologramData data : locations) {
                final LeaderboardHologramType type = LeaderboardHologramType.fromName(data.leaderboardType());
                if (type == null && INSTANCE.getLeaderboardManager().getLeaderboard(data.leaderboardType()) == null)
                    continue;

                // Convert old PLANET_TOTAL_POINTS / PLANET_<SKILL> locations to a rotating planet hologram.
                final LeaderboardHologramData normalized = new LeaderboardHologramData(
                        data.locationData(), type == null ? data.leaderboardType() : type.name()
                );
                this.add(normalized, new LeaderboardHologram(normalized));
            }

            this.startRefreshTask();
        }));
    }

    private void tick() {
        if (!this.dirtyLeaderboards.isEmpty()) {
            final Set<String> changed = Set.copyOf(this.dirtyLeaderboards);
            this.dirtyLeaderboards.removeAll(changed);

            for (String name : changed)
                this.linesManager.refresh(name);

            for (LeaderboardHologram hologram : this.pool.getHolograms()) {
                if (changed.contains(hologram.getCurrentLeaderboardName()))
                    hologram.update();
            }
        }

        final Integer configuredDuration = LeaderboardConfig.Planet.HOLOGRAM_PAGE_DURATION_SECONDS.get();
        final int duration = configuredDuration == null ? 15 : Math.max(1, configuredDuration);
        if (++this.elapsedPageSeconds < duration) return;

        this.elapsedPageSeconds = 0;
        this.planetPage = (this.planetPage + 1) % LeaderboardHologramType.PLANET.getPages().size();
        for (LeaderboardHologram hologram : this.pool.getHolograms()) {
            if (hologram.getType() == LeaderboardHologramType.PLANET)
                hologram.update();
        }
    }
}
