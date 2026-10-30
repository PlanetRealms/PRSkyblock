package com.planetrealms.skyblock.leaderboard.hologram;

import com.google.common.reflect.TypeToken;
import com.google.gson.Gson;
import com.planetrealms.commons.data.DataSavingManager;
import com.planetrealms.commons.data.SavingDataMapManager;
import com.planetrealms.skyblock.PRSkyblock;
import com.planetrealms.toolkit.task.Tasks;
import lombok.Getter;
import org.bukkit.Bukkit;
import org.bukkit.scheduler.BukkitTask;
import org.holoeasy.pool.IHologramPool;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.io.File;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

public class LeaderboardHologramManager extends SavingDataMapManager<LeaderboardHologramData, LeaderboardHologram> {
    @Getter
    private final LeaderboardHologramLinesManager linesManager = new LeaderboardHologramLinesManager();
    private final IHologramPool<LeaderboardHologram> pool = PRSkyblock.INSTANCE.getHoloEasy().startPool(128, true, false);
    private final Set<String> dirtyLeaderboards = ConcurrentHashMap.newKeySet();

    private BukkitTask refreshTask;

    public LeaderboardHologramManager(@NotNull PRSkyblock plugin, @NotNull DataSavingManager dataSavingManager, @NotNull Gson gson) {
        super(
                plugin.getFileLoader(),
                dataSavingManager,
                gson.newBuilder().setPrettyPrinting().create(),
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

    public @NotNull List<@NotNull LeaderboardHologram> getOrderedHolograms() {
        final List<LeaderboardHologram> holograms = new ArrayList<>(this.getValues());
        holograms.sort(Comparator.comparing(hologram -> hologram.getHologramData().id()));
        return List.copyOf(holograms);
    }

    public @Nullable LeaderboardHologram getHologram(@NotNull String id) {
        for (LeaderboardHologram hologram : this.getValues()) {
            if (hologram.getHologramData().id().equalsIgnoreCase(id))
                return hologram;
        }
        return null;
    }

    public boolean removeHologram(@NotNull String id) {
        final LeaderboardHologram hologram = this.getHologram(id);
        if (hologram == null) return false;

        hologram.hide(this.pool);
        this.remove(hologram.getHologramData());
        this.saveAction();
        return true;
    }

    @Override
    public boolean add(@NotNull LeaderboardHologramData key, @NotNull LeaderboardHologram value) {
        if (this.getHologram(key.id()) != null)
            return false;

        // Fill the static ranking lines before constructing HoloEasy line entities.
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
        return this.getOrderedHolograms().stream()
                .map(LeaderboardHologram::getHologramData)
                .toList();
    }

    @Override
    public void loadSetAction(@NotNull Object object) {
        final List<LeaderboardHologramData> locations = (List<LeaderboardHologramData>) object;

        INSTANCE.getTaskScheduler().schedule(Tasks.sync(INSTANCE, ctx -> {
            Set.copyOf(this.pool.getHolograms()).forEach(hologram -> hologram.hide(this.pool));
            this.clear();
            this.linesManager.refresh();

            for (LeaderboardHologramData data : locations)
                this.add(data, new LeaderboardHologram(data));
        }));
    }

    private void tick() {
        if (this.dirtyLeaderboards.isEmpty()) return;

        final Set<String> changed = Set.copyOf(this.dirtyLeaderboards);
        this.dirtyLeaderboards.removeAll(changed);

        for (String name : changed)
            this.linesManager.refresh(name);

        for (LeaderboardHologram hologram : this.pool.getHolograms()) {
            for (String name : hologram.getPages()) {
                if (changed.contains(name))
                    hologram.updateLeaderboard(name);
            }
        }
    }
}
