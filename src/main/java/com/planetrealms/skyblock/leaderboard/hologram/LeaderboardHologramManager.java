package com.planetrealms.skyblock.leaderboard.hologram;

import com.google.gson.Gson;
import com.planetrealms.commons.data.DataSavingManager;
import com.planetrealms.commons.data.SavingDataMapManager;
import com.planetrealms.commons.utils.TimeUtils;
import com.planetrealms.skyblock.PRSkyblock;
import com.planetrealms.skyblock.leaderboard.AbstractLeaderboard;
import com.planetrealms.skyblock.leaderboard.config.LeaderboardHologramConfig;
import com.planetrealms.skyblock.leaderboard.entry.LeaderboardEntry;
import com.planetrealms.toolkit.task.TaskContext;
import com.planetrealms.toolkit.task.Tasks;
import org.bukkit.entity.Player;
import org.holoeasy.pool.IHologramPool;
import org.jetbrains.annotations.NotNullByDefault;
import org.jetbrains.annotations.Nullable;

import java.io.File;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@NotNullByDefault
public class LeaderboardHologramManager extends SavingDataMapManager<String, LeaderboardHologram> {
    private static final long REFRESH_INTERVAL_TICKS = 20L * 30L;

    private final IHologramPool<LeaderboardHologram> pool = INSTANCE.getHoloEasy().startPool(128, true, false);
    private volatile Map<String, List<TopEntry>> entries = Map.of();
    private @Nullable TaskContext refreshTask;

    public LeaderboardHologramManager(PRSkyblock plugin, DataSavingManager dataSavingManager, Gson gson) {
        super(
                plugin.getFileLoader(),
                dataSavingManager,
                gson.newBuilder().setPrettyPrinting().create(),
                new File(plugin.getDataFolder(), "leaderboards/hologram_locations.json"),
                LeaderboardHologramData[].class,
                false
        );
    }

    public void reload() {
        INSTANCE.getLeaderboardHologramConfigManager().loadAction(false);
        this.loadAction(false);
    }

    @Override
    public boolean add(String id, LeaderboardHologram hologram) {
        if (this.has(id) || hologram.getConfig().pages().stream()
                .anyMatch(page -> INSTANCE.getLeaderboardManager().getLeaderboard(page) == null))
            return false;

        if (!super.add(id, hologram))
            return false;

        this.refreshEntries();
        hologram.displayLines();
        hologram.show(this.pool);

        if (this.refreshTask == null)
            this.refreshTask = INSTANCE.getTaskScheduler().schedule(
                    Tasks.timer(INSTANCE, REFRESH_INTERVAL_TICKS, REFRESH_INTERVAL_TICKS, _ -> this.refresh())
            );

        return true;
    }

    @Override
    public boolean remove(String id) {
        final LeaderboardHologram hologram = this.get(id);
        if (hologram == null) return false;

        hologram.hide(this.pool);
        super.remove(id);
        this.saveAction();

        if (this.getKeys().isEmpty() && this.refreshTask != null) {
            this.refreshTask.cancel();
            this.refreshTask = null;
            this.entries = Map.of();
        }
        return true;
    }

    @Override
    public Object getSaveObject() {
        return this.getValues().stream()
                .map(LeaderboardHologram::getHologramData)
                .sorted(Comparator.comparing(LeaderboardHologramData::id, String.CASE_INSENSITIVE_ORDER))
                .toArray(LeaderboardHologramData[]::new);
    }

    @Override
    public void loadSetAction(Object object) {
        final LeaderboardHologramData[] locations = (LeaderboardHologramData[]) object;

        INSTANCE.getTaskScheduler().schedule(Tasks.sync(INSTANCE, _ -> {
            Set.copyOf(this.pool.getHolograms()).forEach(hologram -> hologram.hide(this.pool));
            if (this.refreshTask != null) {
                this.refreshTask.cancel();
                this.refreshTask = null;
            }
            this.clear();
            this.entries = Map.of();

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

    public @Nullable TopEntry getEntry(String leaderboardType, int place) {
        final List<TopEntry> top = this.entries.get(leaderboardType);
        return top == null || place < 1 || place > top.size() ? null : top.get(place - 1);
    }

    public static String getValue(String leaderboardName, LeaderboardEntry entry) {
        return leaderboardName.equals("PLAYER_PLAYTIME")
                ? TimeUtils.formatTime((long) entry.getValue() / 1000L)
                : String.valueOf((int) entry.getValue());
    }

    private void refresh() {
        this.refreshEntries();
        for (LeaderboardHologram hologram : this.getValues()) {
            for (Player player : hologram.getPvt().getSeeingPlayers())
                hologram.update(player);
        }
    }

    private void refreshEntries() {
        final Map<String, Integer> ranks = new HashMap<>();
        for (LeaderboardHologram hologram : this.getValues()) {
            for (String page : hologram.getConfig().pages())
                ranks.merge(page, hologram.getConfig().getMaxRank(), Math::max);
        }

        final Map<String, List<TopEntry>> updated = new HashMap<>();
        for (Map.Entry<String, Integer> rank : ranks.entrySet()) {
            final AbstractLeaderboard leaderboard = INSTANCE.getLeaderboardManager().getLeaderboard(rank.getKey());
            if (leaderboard == null) continue;

            updated.put(rank.getKey(), leaderboard.getTopEntries(rank.getValue()).stream()
                    .map(entry -> new TopEntry(
                            INSTANCE.getPlayerManager().getPlayerNameByIdSafe(entry.getUniqueId()),
                            getValue(rank.getKey(), entry)
                    ))
                    .toList());
        }

        this.entries = Map.copyOf(updated);
    }

    public record TopEntry(String name, String value) {
    }
}
