package com.planetrealms.skyblock.leaderboard;

import com.planetrealms.skyblock.leaderboard.entry.LeaderboardEntry;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNullByDefault;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.Unmodifiable;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@NotNullByDefault
public abstract class AbstractLeaderboard {
    private final List<LeaderboardEntry> entries = new ArrayList<>();
    private final Map<UUID, Integer> positions = new HashMap<>();
    private boolean loading;

    public abstract String getLeaderboardName();

    public abstract void loadAction(LeaderboardLoadContext context);

    public abstract @Nullable LeaderboardEntry getEntry(Player player);

    @Unmodifiable
    public synchronized List<LeaderboardEntry> getEntries() {
        return List.copyOf(this.entries);
    }

    @Unmodifiable
    public synchronized List<LeaderboardEntry> getTopEntries(int limit) {
        return List.copyOf(this.entries.subList(0, Math.clamp(limit, 0, this.entries.size())));
    }

    public synchronized void addEntry(LeaderboardEntry entry) {
        if (this.loading) {
            this.entries.add(entry);
            return;
        }

        final int existingIndex = this.positions.getOrDefault(entry.getUniqueId(), -1);
        if (existingIndex >= 0)
            this.entries.remove(existingIndex);

        this.entries.add(entry);
        this.sort();
    }

    public synchronized void removeEntry(UUID uniqueId) {
        final Integer index = this.positions.get(uniqueId);
        if (index == null) return;

        this.entries.remove((int) index);
        this.positions.remove(uniqueId);
        this.reindex(index, this.entries.size() - 1);
    }

    public synchronized void sort() {
        this.entries.sort(Comparator.comparingDouble(LeaderboardEntry::getValue).reversed());
        this.positions.clear();
        this.reindex(0, this.entries.size() - 1);
    }

    public synchronized void reload(LeaderboardLoadContext context) {
        this.entries.clear();
        this.positions.clear();
        this.loading = true;
        try {
            this.loadAction(context);
        } finally {
            this.loading = false;
        }
        this.sort();
    }

    public synchronized void modifyEntry(LeaderboardEntry entry, double newValue) {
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

        this.entries.add(low, entry.withValue(newValue));
        this.reindex(
                previousIndex == null
                        ? low
                        : Math.min(previousIndex, low),
                previousIndex == null
                        ? this.entries.size() - 1
                        : Math.max(previousIndex, low)
        );
    }

    public synchronized int getIndex(LeaderboardEntry entry) {
        return this.positions.getOrDefault(entry.getUniqueId(), -1);
    }

    private void reindex(int start, int end) {
        for (int index = start; index <= end; index++)
            this.positions.put(this.entries.get(index).getUniqueId(), index);
    }
}
