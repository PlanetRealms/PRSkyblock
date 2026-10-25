package com.planetrealms.skyblock.leaderboard;

import com.planetrealms.skyblock.leaderboard.entry.LeaderboardEntry;
import net.kyori.adventure.text.Component;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

public abstract class AbstractLeaderboard {
    private final @NotNull List<@NotNull LeaderboardEntry> entries = new ArrayList<>();
    private final @NotNull Map<@NotNull UUID, @NotNull Integer> positions = new HashMap<>();
    private boolean loading;

    public abstract @NotNull String getLeaderboardName();
    public abstract void loadAction();
    public abstract @Nullable LeaderboardEntry getEntry(@NotNull Player player);
    public abstract @NotNull List<@NotNull Component> getHologramHeader();
    public abstract @NotNull String getHologramEntry(@NotNull LeaderboardEntry entry, int place);
    public @NotNull String getHologramEntry(@NotNull LeaderboardEntry entry, int place, @Nullable String format) {
        return this.getHologramEntry(entry, place);
    }
    public abstract @NotNull String getNoHologramEntry(int place);

    public synchronized @NotNull List<@NotNull LeaderboardEntry> getEntries() {
        return List.copyOf(this.entries);
    }

    public synchronized @NotNull List<@NotNull LeaderboardEntry> getTopEntries(int limit) {
        return List.copyOf(this.entries.subList(0, Math.min(Math.max(0, limit), this.entries.size())));
    }

    public synchronized void addEntry(@NotNull LeaderboardEntry entry) {
        if (this.loading) {
            this.entries.add(entry);
            return;
        }

        final int existingIndex = this.positions.getOrDefault(entry.getUniqueId(), -1);
        if (existingIndex >= 0)
            this.entries.remove(existingIndex);

        this.entries.add(entry);
        this.sort();
        INSTANCE.getLeaderboardManager().updateHolograms(this.getLeaderboardName());
    }

    public synchronized void removeEntry(@NotNull UUID uniqueId) {
        final Integer index = this.positions.get(uniqueId);
        if (index == null) return;

        this.entries.remove((int) index);
        this.positions.remove(uniqueId);
        this.reindex(index, this.entries.size() - 1);
        INSTANCE.getLeaderboardManager().updateHolograms(this.getLeaderboardName());
    }

    public synchronized void sort() {
        this.entries.sort(Comparator.comparingDouble(LeaderboardEntry::getValue).reversed());
        this.positions.clear();
        this.reindex(0, this.entries.size() - 1);
    }

    public synchronized void reload() {
        this.entries.clear();
        this.positions.clear();
        this.loading = true;
        try {
            this.loadAction();
        } finally {
            this.loading = false;
        }
        this.sort();
    }

    public synchronized void modifyEntry(@NotNull LeaderboardEntry entry, double newValue) {
        final Integer previousIndex = this.positions.get(entry.getUniqueId());
        if (previousIndex != null && Double.compare(this.entries.get(previousIndex).getValue(), newValue) == 0)
            return;

        if (previousIndex != null) {
            this.entries.remove((int) previousIndex);
            this.positions.remove(entry.getUniqueId());
        }

        // Insert into the descending ranking after entries with an equal score.
        int low = 0;
        int high = this.entries.size();
        while (low < high) {
            final int middle = (low + high) >>> 1;
            if (this.entries.get(middle).getValue() >= newValue)
                low = middle + 1;
            else
                high = middle;
        }

        this.entries.add(low, entry.clone(newValue));
        this.reindex(previousIndex == null ? low : Math.min(previousIndex, low),
                previousIndex == null ? this.entries.size() - 1 : Math.max(previousIndex, low));
        INSTANCE.getLeaderboardManager().updateHolograms(this.getLeaderboardName());
    }

    public synchronized int getIndex(@NotNull LeaderboardEntry entry) {
        return this.positions.getOrDefault(entry.getUniqueId(), -1);
    }

    private void reindex(int start, int end) {
        for (int index = start; index <= end; index++)
            this.positions.put(this.entries.get(index).getUniqueId(), index);
    }
}
