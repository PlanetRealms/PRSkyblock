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
    private volatile Snapshot snapshot = new Snapshot(List.of(), Map.of());

    public abstract String getLeaderboardName();

    protected abstract List<? extends LeaderboardEntry> loadAction(LeaderboardLoadContext context);

    public abstract @Nullable LeaderboardEntry getEntry(Player player);

    public String formatValue(double value) {
        return String.valueOf((long) value);
    }

    @Unmodifiable
    public List<LeaderboardEntry> getEntries() {
        return this.snapshot.entries();
    }

    @Unmodifiable
    public List<RankedEntry> getTopEntries(int limit) {
        final Snapshot snapshot = this.snapshot;
        return snapshot.entries().subList(0, Math.clamp(limit, 0, snapshot.entries().size()))
                .stream()
                .map(entry -> new RankedEntry(entry, snapshot.ranks().get(entry.getUniqueId())))
                .toList();
    }

    public int getRank(LeaderboardEntry entry) {
        return this.snapshot.ranks().getOrDefault(entry.getUniqueId(), 0);
    }

    public void reload(LeaderboardLoadContext context) {
        final List<LeaderboardEntry> entries = new ArrayList<>(this.loadAction(context));
        entries.sort(Comparator.comparingDouble(LeaderboardEntry::getValue).reversed()
                .thenComparing(LeaderboardEntry::getUniqueId));

        final Map<UUID, Integer> ranks = new HashMap<>();
        int rank = 0;
        double previousValue = 0;
        for (int index = 0; index < entries.size(); index++) {
            final LeaderboardEntry entry = entries.get(index);
            if (index == 0 || Double.compare(entry.getValue(), previousValue) != 0)
                rank = index + 1;

            ranks.put(entry.getUniqueId(), rank);
            previousValue = entry.getValue();
        }

        this.snapshot = new Snapshot(List.copyOf(entries), Map.copyOf(ranks));
    }

    public record RankedEntry(LeaderboardEntry entry, int rank) {
    }

    private record Snapshot(@Unmodifiable List<LeaderboardEntry> entries,
                            @Unmodifiable Map<UUID, Integer> ranks) {
    }
}
