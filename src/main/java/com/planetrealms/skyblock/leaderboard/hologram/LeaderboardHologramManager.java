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
import java.util.HashSet;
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
        if (key.id() == null || key.id().isBlank() || this.getHologram(key.id()) != null)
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

        // Saved location files are loaded asynchronously. Packet-backed holograms are managed on the server thread.
        INSTANCE.getTaskScheduler().schedule(Tasks.sync(INSTANCE, ctx -> {
            Set.copyOf(this.pool.getHolograms()).forEach(hologram -> hologram.hide(this.pool));
            this.pool.getHolograms().clear();
            this.clear();

            this.linesManager.refresh();

            // Backwards compatibility for previously placed holograms without a string ID.
            // Reserve all existing IDs first so legacy-N cannot collide with a user-created ID.
            final Set<String> reserved = new HashSet<>();
            for (LeaderboardHologramData data : locations) {
                if (data.id() != null && !data.id().isBlank())
                    reserved.add(data.id().toLowerCase(java.util.Locale.ROOT));
            }

            int legacyNumber = 1;
            final Set<String> assigned = new HashSet<>();
            boolean migrated = false;
            for (LeaderboardHologramData data : locations) {
                final LeaderboardHologramType type = LeaderboardHologramType.fromName(data.leaderboardType());
                if (type == null && INSTANCE.getLeaderboardManager().getLeaderboard(data.leaderboardType()) == null)
                    continue;

                String id = data.id();
                if (id == null || id.isBlank() || assigned.contains(id.toLowerCase(java.util.Locale.ROOT))) {
                    do {
                        id = "legacy-" + legacyNumber++;
                    } while (reserved.contains(id));
                    reserved.add(id);
                    migrated = true;
                }
                assigned.add(id.toLowerCase(java.util.Locale.ROOT));

                final String leaderboardType = type == null ? data.leaderboardType() : type.name();
                if (!leaderboardType.equals(data.leaderboardType()))
                    migrated = true;

                final LeaderboardHologramData normalized = new LeaderboardHologramData(id, data.locationData(), leaderboardType);
                this.add(normalized, new LeaderboardHologram(normalized));
            }

            // Persist the migration, including legacy hologram IDs, so they remain stable after restart.
            if (migrated)
                this.saveAction();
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
