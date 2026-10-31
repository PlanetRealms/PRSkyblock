package com.planetrealms.skyblock.leaderboard.hologram;

import com.google.common.reflect.TypeToken;
import com.google.gson.Gson;
import com.planetrealms.commons.data.DataSavingManager;
import com.planetrealms.commons.data.SavingDataMapManager;
import com.planetrealms.skyblock.PRSkyblock;
import com.planetrealms.skyblock.leaderboard.config.LeaderboardHologramConfig;
import com.planetrealms.toolkit.task.Tasks;
import lombok.Getter;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitTask;
import org.holoeasy.pool.IHologramPool;
import org.jetbrains.annotations.NotNull;

import java.io.File;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Set;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

public class LeaderboardHologramManager extends SavingDataMapManager<String, LeaderboardHologram> {
    private static final long REFRESH_INTERVAL_TICKS = 20L * 30L;

    @Getter
    private final LeaderboardHologramLinesManager linesManager = new LeaderboardHologramLinesManager();
    private final IHologramPool<LeaderboardHologram> pool = PRSkyblock.INSTANCE.getHoloEasy().startPool(128, true, false);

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
        INSTANCE.getLeaderboardHologramConfigManager().loadAction(false);
        this.loadAction(false);
    }

    @Override
    public boolean add(@NotNull String id, @NotNull LeaderboardHologram hologram) {
        if (this.has(id))
            return false;

        for (String name : hologram.getPages()) {
            if (INSTANCE.getLeaderboardManager().getLeaderboard(name) == null)
                return false;
        }

        if (!super.add(id, hologram))
            return false;

        this.linesManager.refresh();
        hologram.displayLines();
        hologram.show(this.pool);

        if (this.refreshTask == null || this.refreshTask.isCancelled()) {
            // FIXME nuhuh
            this.refreshTask = Bukkit.getScheduler().runTaskTimer(INSTANCE, this::refresh, REFRESH_INTERVAL_TICKS, REFRESH_INTERVAL_TICKS);
        }
        return true;
    }

    @Override
    public boolean remove(@NotNull String id) {
        final LeaderboardHologram hologram = this.get(id);
        if (hologram == null) return false;

        hologram.hide(this.pool);
        super.remove(id);
        this.saveAction();

        if (this.getKeys().isEmpty() && this.refreshTask != null) {
            this.refreshTask.cancel();
            this.refreshTask = null;
        }
        return true;
    }

    @Override
    public @NotNull Object getSaveObject() {
        return this.getValues().stream()
                .map(LeaderboardHologram::getHologramData)
                .sorted(Comparator.comparing(LeaderboardHologramData::id, String.CASE_INSENSITIVE_ORDER))
                .toList();
    }

    @Override
    public void loadSetAction(@NotNull Object object) {
        final List<LeaderboardHologramData> locations = (List<LeaderboardHologramData>) object;

        INSTANCE.getTaskScheduler().schedule(Tasks.sync(INSTANCE, ctx -> {
            Set.copyOf(this.pool.getHolograms()).forEach(hologram -> hologram.hide(this.pool));
            if (this.refreshTask != null) {
                this.refreshTask.cancel();
                this.refreshTask = null;
            }
            this.clear();

            for (LeaderboardHologramData data : locations) {
                final LeaderboardHologramConfig config = data.configId() == null ? null
                        : INSTANCE.getLeaderboardHologramConfigManager().get(data.configId().toLowerCase(Locale.ROOT));
                if (config == null) {
                    INSTANCE.getLogger().warning("Unknown hologram config for placed hologram " + data.id() + ": " + data.configId());
                    continue;
                }

                if (!this.add(data.id().toLowerCase(Locale.ROOT), new LeaderboardHologram(data, config)))
                    INSTANCE.getLogger().warning("Unable to load leaderboard hologram " + data.id() + ": one of its leaderboards is missing");
            }
        }));
    }

    private void refresh() {
        this.linesManager.refresh();
        for (LeaderboardHologram hologram : this.getValues()) {
            for (Player player : hologram.getPvt().getSeeingPlayers())
                hologram.update(player);
        }
    }
}
