package gg.mylittleplanet.skyblock.leaderboard;

import com.google.common.collect.ListMultimap;
import com.google.common.collect.MultimapBuilder;
import gg.mylittleplanet.toolkit.task.Tasks;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Collections;
import java.util.Comparator;
import java.util.List;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

public class LeaderboardManager {

    private final ListMultimap<LeaderboardType, LeaderboardEntry> leaderboards = MultimapBuilder.enumKeys(LeaderboardType.class)
            .arrayListValues()
            .build();

    public void loadAction() {
        for (LeaderboardType type : LeaderboardType.values()) {
            final List<LeaderboardEntry> entries = type.getLeaderboard().loadAction();
            entries.sort(Collections.reverseOrder(Comparator.comparingLong(LeaderboardEntry::value)));

            this.leaderboards.putAll(type, entries);
        }
    }

    public void reload() {
        this.leaderboards.clear();
        this.loadAction();
        INSTANCE.getLeaderboardHologramManager().reload();

    }

    public void addEntry(@NotNull LeaderboardType type, @NotNull LeaderboardEntry entry) {
        final List<LeaderboardEntry> entries = this.leaderboards.get(type);
        entries.addLast(entry);
    }

    /**
     * Modify the entry of an entry inside the leaderboard. This is done by getting the index,
     * then performing a linear search starting from the index for a higher/lower value.
     * @param type Leaderboard type
     * @param currentEntry Current entry. Must be before the change.
     * @param newValue New value.
     */
    public void modifyEntry(@NotNull LeaderboardType type, @NotNull LeaderboardEntry currentEntry, long newValue) {
        final LeaderboardEntry newEntry = new LeaderboardEntry(
                currentEntry.uniqueId(),
                currentEntry.name(),
                newValue,
                currentEntry.extraData()
        );

        final List<LeaderboardEntry> entries = this.leaderboards.get(type);
        final int index = this.getIndex(type, currentEntry);
        if (index == -1) { // not found
            entries.addLast(newEntry);
            return;
        }

        final long previousPoints = currentEntry.value();
        int newPosition = index;
        if (previousPoints < newValue)
            while (true) {
                final LeaderboardEntry entry = this.getEntry(entries, newPosition - 1);
                if (entry == null || entry.value() > newValue)
                    break;

                newPosition--;
            }
        else if (previousPoints > newValue)
            while (true) {
                final LeaderboardEntry entry = this.getEntry(entries, newPosition + 1);
                if (entry == null || entry.value() < newValue)
                    break;

                newPosition++;
            }
        else
            return;


        entries.remove(index);
        entries.add(newPosition, newEntry);

        this.updateHolograms();
    }

    /**
     * This tries to look up the index for a specific entry.
     * It performs a binary search first, then finds the two boundaries with the same value.
     * Finally, it iterates over those 2 boundaries and finds the entry with the correct ID.
     * @param leaderboardType leaderboard type
     * @param entry entry to search for
     * @return Entry index, or -1 if not found
     */
    public int getIndex(@NotNull LeaderboardType leaderboardType, @NotNull LeaderboardEntry entry) {
        final List<LeaderboardEntry> entries = this.getLeaderboard(leaderboardType);
        return this.findEntries(entries, entry);
    }

    private int findEntries(@NotNull List<@NotNull LeaderboardEntry> entries, @NotNull LeaderboardEntry entry) {
        int low = 0;
        int high = entries.size() - 1;
        int result = -1;

        int last = -1;

        while (low <= high) {
            final int mid = low + (high - low) / 2;
            final LeaderboardEntry found = entries.get(mid);
            System.out.println("Comparing entry " + entry.value() + " to found " + found.value());
            if (found.value() == entry.value()) {
                result = mid; // Found a match, but keep searching left
                if (last == -1)
                    last = this.findLast(entries, entry, result, low, high);
                high = mid - 1;
            } else if (found.value() > entry.value())
                low = mid + 1;
            else
                high = mid - 1;
        }

        System.out.println("Found entries! " + result + " and " + last);

        if (result == -1) return -1;

        for (int i = result; i <= last; i++) {
            final LeaderboardEntry found = entries.get(i);
            if (entry.uniqueId().equals(found.uniqueId()))
                return i;
        }

        return -1;
    }

    private int findLast(@NotNull List<@NotNull LeaderboardEntry> entries, @NotNull LeaderboardEntry entry, int startingPoint, int low, int high) {
        int result = startingPoint;

        while (low <= high) {
            final int mid = low + (high - low) / 2;
            final LeaderboardEntry found = entries.get(mid);
            if (found.value() == entry.value()) {
                result = mid; // Found a match, but keep searching right
                low = mid + 1;
            } else if (found.value() > entry.value())
                low = mid + 1;
            else
                high = mid - 1;
        }

        return result;
    }

    public @NotNull List<@NotNull LeaderboardEntry> getLeaderboard(@NotNull LeaderboardType leaderboardType) {
        return this.leaderboards.get(leaderboardType);
    }

    private void updateHolograms() {
        INSTANCE.getTaskScheduler().schedule(Tasks.sync(INSTANCE, ctx ->
                INSTANCE.getLeaderboardHologramManager().updateHolograms()
        ));
    }

    private @Nullable LeaderboardEntry getEntry(@NotNull List<@NotNull LeaderboardEntry> entries, int index) {
        return (entries.size() > index && index >= 0)
                ? entries.get(index)
                : null;
    }
}
