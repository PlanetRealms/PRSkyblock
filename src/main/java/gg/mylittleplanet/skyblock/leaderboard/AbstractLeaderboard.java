package gg.mylittleplanet.skyblock.leaderboard;

import gg.mylittleplanet.skyblock.leaderboard.entry.LeaderboardEntry;
import lombok.Getter;
import net.kyori.adventure.text.Component;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@Getter
public abstract class AbstractLeaderboard {
    private final @NotNull List<@NotNull LeaderboardEntry> entries = new ArrayList<>();

    /**
     * Get the leaderboard name. This must be unique.
     * @return Leaderboard name
     */
    public abstract @NotNull String getLeaderboardName();

    /**
     * Loads leaderboard entries into memory.
     * Use the addEntry method to add entries into the leaderboard.
     * Sorting is not necessary, it'll be done after the entries are loaded.
     */
    public abstract void loadAction();

    /**
     * Get an entry for a player.
     * @param player Player to get entry for
     * @return Leaderboard entry. Can be null if not found.
     */
    public abstract @Nullable LeaderboardEntry getEntry(@NotNull Player player);

    /**
     * Gets the hologram header components.
     * @return Hologram header components
     */
    public abstract @NotNull List<@NotNull Component> getHologramHeader();

    /**
     * Gets a hologram entry string.
     * @param entry Entry data
     * @param place Leaderboard place
     * @return Hologram entry string
     */
    public abstract @NotNull String getHologramEntry(@NotNull LeaderboardEntry entry, int place);

    /**
     * Gets a hologram when no entry is present.
     * @param place Leaderboard place
     * @return Hologram string
     */
    public abstract @NotNull String getNoHologramEntry(int place);

    /**
     * Adds an entry to the leaderboard, at the last place.
     * @param entry Leaderboard entry.
     */
    public void addEntry(@NotNull LeaderboardEntry entry) {
        this.entries.addLast(entry);
    }

    /**
     * Sort the entries.
     */
    public void sort() {
        this.entries.sort(Collections.reverseOrder(Comparator.comparingDouble(LeaderboardEntry::getValue)));
    }

    /**
     * Reload the leaderboard data.
     */
    public void reload() {
        this.entries.clear();
        this.loadAction();
        this.sort();
    }

    /**
     * Modify the entry of an entry inside the leaderboard. This is done by getting the index,
     * then performing a linear search starting from the index for a higher/lower value.
     * @param currentEntry Current entry. Must be before the change.
     * @param newValue New value.
     */
    public void modifyEntry(@NotNull LeaderboardEntry currentEntry, double newValue) {
        final LeaderboardEntry newEntry = currentEntry.clone(newValue);

        final int index = this.getIndex(currentEntry);
        if (index == -1) { // not found
            this.entries.addLast(newEntry);
            return;
        }

        final double previousPoints = currentEntry.getValue();
        int newPosition = index;
        if (previousPoints < newValue)
            while (true) {
                final LeaderboardEntry entry = this.getEntry(newPosition - 1);
                if (entry == null || entry.getValue() > newValue)
                    break;

                newPosition--;
            }
        else if (previousPoints > newValue)
            while (true) {
                final LeaderboardEntry entry = this.getEntry(newPosition + 1);
                if (entry == null || entry.getValue() < newValue)
                    break;

                newPosition++;
            }
        else
            return;


        this.entries.remove(index);
        this.entries.add(newPosition, newEntry);

        INSTANCE.getLeaderboardManager().updateHolograms();
    }

    /**
     * This tries to look up the index for a specific entry.
     * It performs a binary search first, then finds the two boundaries with the same value.
     * Finally, it iterates over those 2 boundaries and finds the entry with the correct ID.
     *
     * @param entry entry to search for
     * @return Entry index, or -1 if not found
     */
    public int getIndex(@NotNull LeaderboardEntry entry) {
        int low = 0;
        int high = this.entries.size() - 1;
        int result = -1;

        int last = -1;

        while (low <= high) {
            final int mid = low + (high - low) / 2;
            final LeaderboardEntry found = this.entries.get(mid);
            if (found.getValue() == entry.getValue()) {
                result = mid; // Found a match, but keep searching left
                if (last == -1)
                    last = this.findLast(entry, result, low, high);
                high = mid - 1;
            } else if (found.getValue() > entry.getValue())
                low = mid + 1;
            else
                high = mid - 1;
        }

        if (result == -1) return -1;

        for (int i = result; i <= last; i++) {
            final LeaderboardEntry found = this.entries.get(i);
            if (entry.getUniqueId().equals(found.getUniqueId()))
                return i;
        }

        return -1;
    }

    private int findLast(@NotNull LeaderboardEntry entry, int startingPoint, int low, int high) {
        int result = startingPoint;

        while (low <= high) {
            final int mid = low + (high - low) / 2;
            final LeaderboardEntry found = this.entries.get(mid);
            if (found.getValue() == entry.getValue()) {
                result = mid; // Found a match, but keep searching right
                low = mid + 1;
            } else if (found.getValue() > entry.getValue())
                low = mid + 1;
            else
                high = mid - 1;
        }

        return result;
    }

    private @Nullable LeaderboardEntry getEntry(int index) {
        return (this.entries.size() > index && index >= 0)
                ? this.entries.get(index)
                : null;
    }
}


