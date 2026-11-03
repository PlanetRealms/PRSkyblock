package com.planetrealms.skyblock.leaderboard.hologram;

import com.google.gson.Gson;
import com.planetrealms.commons.data.DataSavingManager;
import com.planetrealms.commons.data.SavingDataMapManager;
import com.planetrealms.skyblock.PRSkyblock;
import com.planetrealms.skyblock.leaderboard.AbstractLeaderboard;
import com.planetrealms.toolkit.task.Tasks;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.holoeasy.pool.IHologramPool;
import org.jetbrains.annotations.NotNullByDefault;
import org.jetbrains.annotations.Nullable;

import java.io.File;
import java.util.*;
import java.util.stream.Collectors;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@NotNullByDefault
public class LeaderboardHologramManager extends SavingDataMapManager<String, LeaderboardHologram> {
    private final IHologramPool<LeaderboardHologram> pool = INSTANCE.getHoloEasy().startPool(128, true, false);
    private volatile Map<String, List<TopEntry>> entries = Map.of();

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

    @Override
    public boolean add(String id, LeaderboardHologram hologram) {
        if (this.has(id) || hologram.getConfig().pages().stream()
                .anyMatch(page -> INSTANCE.getLeaderboardManager().get(page) == null)
        ) return false;

        if (!super.add(id, hologram))
            return false;

        this.refreshEntries();
        hologram.displayLines();
        hologram.show(this.pool);

        return true;
    }

    @Override
    public boolean remove(String id) {
        final LeaderboardHologram hologram = this.get(id);
        if (hologram == null) return false;

        hologram.hide(this.pool);
        super.remove(id);
        this.saveAction();

        return true;
    }

    @Override
    public Object getSaveObject() {
        return this.getValues().stream()
                .map(LeaderboardHologram::getHologramData)
                .toArray(LeaderboardHologramData[]::new);
    }

    @Override
    public void reload(boolean createDefault) {
        if (!this.getFile().exists() && !createDefault)
            this.loadSetAction(new LeaderboardHologramData[0]);
        else
            this.loadAction(createDefault);
    }

    @Override
    public void loadSetAction(Object object) {
        final LeaderboardHologramData[] locations = (LeaderboardHologramData[]) object;
        if (Bukkit.isPrimaryThread())
            this.loadHolograms(locations);
        else
            INSTANCE.getTaskScheduler().schedule(Tasks.sync(INSTANCE, _ -> this.loadHolograms(locations)));
    }

    private void loadHolograms(LeaderboardHologramData[] locations) {
        this.getValues().forEach(hologram -> hologram.hide(this.pool));

        this.set(Arrays.stream(locations)
                .map(data -> {
                    final var holoConfig = INSTANCE.getLeaderboardHologramConfigManager().get(data.configId().toLowerCase(Locale.ROOT));
                    return holoConfig == null ? null : new LeaderboardHologram(data, holoConfig);
                })
                .filter(Objects::nonNull)
                .map(hologram -> Map.entry(hologram.getHologramData().id().toLowerCase(Locale.ROOT), hologram))
                .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue))
        );

        this.refreshEntries();
        for (LeaderboardHologram hologram : this.getValues()) {
            hologram.displayLines();
            hologram.show(this.pool);
        }
    }

    public @Nullable TopEntry getEntry(String leaderboardType, int place) {
        final List<TopEntry> top = this.entries.get(leaderboardType);
        return top == null || place < 1 || place > top.size() ? null : top.get(place - 1);
    }

    public void refresh() {
        this.refreshEntries();
        for (LeaderboardHologram hologram : this.getValues()) {
            for (Player player : hologram.getPvt().getSeeingPlayers())
                hologram.update(player);
        }
    }

    private void refreshEntries() {
        final Map<String, Integer> ranks = new HashMap<>();
        for (LeaderboardHologram hologram : this.getValues()) {
            final int maxRank = hologram.getConfig().getMaxRank();
            for (String page : hologram.getConfig().pages())
                ranks.merge(page, maxRank, Math::max);
        }

        final Map<String, List<TopEntry>> updated = new HashMap<>();
        for (Map.Entry<String, Integer> rank : ranks.entrySet()) {
            final AbstractLeaderboard leaderboard = INSTANCE.getLeaderboardManager().get(rank.getKey());
            if (leaderboard == null) continue;

            updated.put(rank.getKey(), leaderboard.getTopEntries(rank.getValue()).stream()
                    .map(rankedEntry -> new TopEntry(
                            INSTANCE.getPlayerManager().getPlayerNameByIdSafe(rankedEntry.entry().getUniqueId()),
                            leaderboard.formatValue(rankedEntry.entry().getValue()),
                            rankedEntry.rank()
                    ))
                    .toList());
        }

        this.entries = Map.copyOf(updated);
    }

    public record TopEntry(String name, String value, int rank) {
    }
}
