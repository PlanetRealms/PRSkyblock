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
    private final @NotNull Map<@NotNull UUID, @NotNull LeaderboardEntry> entriesById = new HashMap<>();

    public abstract @NotNull String getLeaderboardName();
    public abstract void loadAction();
    public abstract @Nullable LeaderboardEntry getEntry(@NotNull Player player);
    public abstract @NotNull List<@NotNull Component> getHologramHeader();
    public abstract @NotNull String getHologramEntry(@NotNull LeaderboardEntry entry, int place);
    public abstract @NotNull String getNoHologramEntry(int place);

    /**
     * Adds an entry while a leaderboard is being bulk-loaded. Entries are sorted
     * once after {@link #loadAction()} finishes.
     */
    protected synchronized void addEntry(@NotNull LeaderboardEntry entry) {
        final LeaderboardEntry previous = this.entriesById.put(entry.getUniqueId(), entry);
        if (previous != null)
            this.entries.remove(previous);

        this.entries.addLast(entry);
    }

    /**
     * Inserts or replaces a live entry while preserving rank order.
     */
    public synchronized void upsertEntry(@NotNull LeaderboardEntry entry) {
        final LeaderboardEntry previous = this.entriesById.get(entry.getUniqueId());
        if (previous != null)
            this.removeEntry(previous);

        this.insertSorted(entry);
        this.entriesById.put(entry.getUniqueId(), entry);
        INSTANCE.getLeaderboardManager().updateHolograms();
    }

    public synchronized void sort() {
        this.entries.sort(
                Comparator.comparingDouble(LeaderboardEntry::getValue)
                        .reversed()
        );
    }

    public synchronized void reload() {
        this.entries.clear();
        this.entriesById.clear();

        this.loadAction();
        this.sort();
    }

    /**
     * Replaces an entry with a new value while preserving rank order.
     *
     * <p>The entry is resolved by UUID instead of relying on the supplied value
     * still matching the in-memory value. This avoids duplicate entries when
     * remote updates arrive with slightly stale snapshots.</p>
     */
    public synchronized void modifyEntry(@NotNull LeaderboardEntry currentEntry, double newValue) {
        final UUID uniqueId = currentEntry.getUniqueId();
        final LeaderboardEntry previous = this.entriesById.get(uniqueId);

        if (previous != null && Double.compare(previous.getValue(), newValue) == 0)
            return;

        if (previous != null)
            this.removeEntry(previous);

        final LeaderboardEntry newEntry = currentEntry.clone(newValue);
        this.insertSorted(newEntry);
        this.entriesById.put(uniqueId, newEntry);

        INSTANCE.getLeaderboardManager().updateHolograms();
    }

    public synchronized int getIndex(@NotNull LeaderboardEntry entry) {
        final LeaderboardEntry storedEntry = this.entriesById.get(entry.getUniqueId());
        if (storedEntry == null)
            return -1;

        final int sortedIndex = this.findSortedIndex(storedEntry);
        if (sortedIndex != -1)
            return sortedIndex;

        return this.entries.indexOf(storedEntry);
    }

    public synchronized @Nullable LeaderboardEntry getRankedEntry(int index) {
        if (index < 0 || index >= this.entries.size())
            return null;

        return this.entries.get(index);
    }

    public synchronized @NotNull List<@NotNull LeaderboardEntry> getEntries() {
        return List.copyOf(this.entries);
    }

    private void removeEntry(@NotNull LeaderboardEntry entry) {
        final int index = this.findSortedIndex(entry);
        if (index != -1)
            this.entries.remove(index);
        else
            this.entries.remove(entry);
    }

    private void insertSorted(@NotNull LeaderboardEntry entry) {
        int low = 0;
        int high = this.entries.size();

        while (low < high) {
            final int mid = (low + high) >>> 1;
            if (this.entries.get(mid).getValue() >= entry.getValue())
                low = mid + 1;
            else
                high = mid;
        }

        this.entries.add(low, entry);
    }

    private int findSortedIndex(@NotNull LeaderboardEntry entry) {
        int low = 0;
        int high = this.entries.size() - 1;

        while (low <= high) {
            final int mid = (low + high) >>> 1;
            final LeaderboardEntry found = this.entries.get(mid);
            final int comparison = Double.compare(found.getValue(), entry.getValue());

            if (comparison > 0) {
                low = mid + 1;
                continue;
            }

            if (comparison < 0) {
                high = mid - 1;
                continue;
            }

            int first = mid;
            while (
                    first > 0
                            && Double.compare(this.entries.get(first - 1).getValue(), entry.getValue()) == 0
            )
                first--;

            for (int i = first; i < this.entries.size(); i++) {
                final LeaderboardEntry candidate = this.entries.get(i);
                if (Double.compare(candidate.getValue(), entry.getValue()) != 0)
                    break;

                if (candidate.getUniqueId().equals(entry.getUniqueId()))
                    return i;
            }

            return -1;
        }

        return -1;
    }
}
