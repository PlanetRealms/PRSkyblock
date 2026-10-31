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
    public List<LeaderboardEntry> getTopEntries(int limit) {
        final List<LeaderboardEntry> entries = this.snapshot.entries();
        return entries.subList(0, Math.clamp(limit, 0, entries.size()));
    }

    public int getIndex(LeaderboardEntry entry) {
        return this.snapshot.positions().getOrDefault(entry.getUniqueId(), -1);
    }

    public void reload(LeaderboardLoadContext context) {
        final List<LeaderboardEntry> entries = new ArrayList<>(this.loadAction(context));
        entries.sort(Comparator.comparingDouble(LeaderboardEntry::getValue).reversed());

        final Map<UUID, Integer> positions = new HashMap<>();
        for (int index = 0; index < entries.size(); index++)
            positions.put(entries.get(index).getUniqueId(), index);

        this.snapshot = new Snapshot(List.copyOf(entries), Map.copyOf(positions));
    }

    private record Snapshot(@Unmodifiable List<LeaderboardEntry> entries,
                            @Unmodifiable Map<UUID, Integer> positions) {
    }
}
