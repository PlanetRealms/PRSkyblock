package com.planetrealms.skyblock.planet.region.hud;

import lombok.experimental.UtilityClass;

import java.util.List;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

/**
 * Immutable, cross-thread-safe HUD snapshots. The Bukkit-side listener
 * prepares every rendered value; BetterHud/PAPI never touches mutable data.
 */
@UtilityClass
public class PlanetRegionHudState {
    private static final long ENTRY_DURATION_MILLIS = 6_000L;
    private static final long ROTATION_MILLIS = 4_000L;
    private static final int VISIBLE_ROWS = 3;
    private static final long PAGE_DURATION_MILLIS = 8_000L;

    private static final ConcurrentMap<UUID, Tracking> TRACKED = new ConcurrentHashMap<>();
    private static final ConcurrentMap<UUID, Entry> ENTRIES = new ConcurrentHashMap<>();

    /** Single task payload; all player-facing strings have been resolved on the main thread. */
    public record Task(
            String key,
            String legacyLine,
            String title,
            String description,
            String amount,
            int percent
    ) {
        public Task {
            if (key == null || legacyLine == null || title == null || description == null || amount == null)
                throw new IllegalArgumentException("HUD task fields cannot be null");
            percent = Math.clamp(percent, 0, 100);
        }
    }

    /**
     * Progress changes each second, but the carousel must only restart when
     * the selection changes. Compare stable keys, not changing task values.
     */
    public static void updateTracked(UUID playerId, List<Task> tasks) {
        if (tasks.isEmpty()) {
            TRACKED.remove(playerId);
            return;
        }

        final List<Task> stableTasks = List.copyOf(tasks);
        final List<String> stableKeys = stableTasks.stream().map(Task::key).toList();
        TRACKED.compute(playerId, (ignored, previous) -> {
            final long now = System.currentTimeMillis();
            final long startedAt = previous != null && previous.keys().equals(stableKeys)
                    ? previous.startedAtMillis()
                    : now;
            final int selectedIndex = rotationIndex(now - startedAt, stableTasks.size());
            final int visiblePage = pageIndex(now - startedAt, stableTasks.size());
            return new Tracking(stableKeys, stableTasks, startedAt, selectedIndex, visiblePage);
        });
    }

    public static void clearTracked(UUID playerId) {
        TRACKED.remove(playerId);
    }

    /**
     * The new compact HUD shows three independent rows. More than three
     * selected tasks are paged in groups, not silently hidden. The page is
     * sampled in the same immutable update as the task values so async
     * PlaceholderAPI calls cannot mix different groups during a transition.
     */
    public static String trackingRow(UUID playerId, int slot) {
        final Task task = visibleTask(playerId, slot);
        return task == null ? "" : formatRow(task);
    }

    public static String trackingRowVisible(UUID playerId, int slot) {
        return visibleTask(playerId, slot) == null ? "0" : "1";
    }

    private static Task visibleTask(UUID playerId, int slot) {
        if (slot < 1 || slot > VISIBLE_ROWS || currentEntry(playerId) != null) return null;
        final Tracking tracking = TRACKED.get(playerId);
        if (tracking == null) return null;

        final int index = tracking.visiblePage() * VISIBLE_ROWS + slot - 1;
        return index >= tracking.tasks().size() ? null : tracking.tasks().get(index);
    }

    static String formatRow(Task task) {
        final String amount = switch (task.amount()) {
            case "COMPLETE" -> "Done";
            case "IN PROGRESS" -> "Pending";
            default -> task.amount().replace(" / ", "/");
        };
        return task.description() + " [" + amount + "]";
    }

    static int pageIndex(long elapsedMillis, int trackedCount) {
        if (trackedCount <= VISIBLE_ROWS) return 0;
        final int pages = (trackedCount + VISIBLE_ROWS - 1) / VISIBLE_ROWS;
        return (int) ((Math.max(0L, elapsedMillis) / PAGE_DURATION_MILLIS) % pages);
    }

    /** Keep older numbered placeholders working with legacy BetterHud layouts. */
    public static String trackedLine(UUID playerId, int slot) {
        if (slot < 1 || slot > 10) return "";
        final Tracking tracking = TRACKED.get(playerId);
        return tracking == null || slot > tracking.tasks().size()
                ? "" : tracking.tasks().get(slot - 1).legacyLine();
    }

    public static String currentTrackedLine(UUID playerId) {
        final Task task = currentTask(playerId);
        return task == null ? "" : task.legacyLine();
    }

    public static String trackingTitle(UUID playerId) {
        final Task task = currentTask(playerId);
        return task == null ? "" : task.title();
    }

    public static String trackingDescription(UUID playerId) {
        final Task task = currentTask(playerId);
        return task == null ? "" : task.description();
    }

    public static String trackingAmount(UUID playerId) {
        final Task task = currentTask(playerId);
        return task == null ? "" : task.amount();
    }

    public static String trackingPercent(UUID playerId) {
        final Task task = currentTask(playerId);
        return task == null ? "" : task.percent() + "%";
    }

    /** BetterHud's listener image expects a numeric placeholder and a fixed max of 100. */
    public static String trackingProgress(UUID playerId) {
        final Task task = currentTask(playerId);
        return task == null ? "0" : Integer.toString(task.percent());
    }

    public static String trackingIndicator(UUID playerId) {
        if (currentEntry(playerId) != null) return "";
        final Tracking tracking = TRACKED.get(playerId);
        if (tracking == null) return "";
        return indicator(tracking.selectedIndex(), tracking.tasks().size());
    }

    /** The panel is conditional: never leave an empty background on screen. */
    public static String hudVisible(UUID playerId) {
        return currentEntry(playerId) != null || TRACKED.containsKey(playerId) ? "1" : "0";
    }

    /** During region entry the tracker is suppressed, including its progress images. */
    public static String trackingVisible(UUID playerId) {
        return currentEntry(playerId) == null && TRACKED.containsKey(playerId) ? "1" : "0";
    }

    public static String entryVisible(UUID playerId) {
        return currentEntry(playerId) != null ? "1" : "0";
    }

    private static Task currentTask(UUID playerId) {
        if (currentEntry(playerId) != null) return null;
        final Tracking tracking = TRACKED.get(playerId);
        if (tracking == null) return null;
        return tracking.tasks().get(tracking.selectedIndex());
    }

    static int rotationIndex(long elapsedMillis, int count) {
        return (int) ((Math.max(0L, elapsedMillis) / ROTATION_MILLIS) % count);
    }

    static String indicator(int index, int count) {
        // A short, font-safe position counter suits the compact scoreboard UI.
        return (index + 1) + "/" + count;
    }

    public static void showEntry(UUID playerId, UUID planetId, String regionId, String text) {
        ENTRIES.put(playerId, new Entry(
                planetId, regionId, text, System.currentTimeMillis() + ENTRY_DURATION_MILLIS
        ));
    }

    public static String entryLine(UUID playerId) {
        final Entry entry = currentEntry(playerId);
        return entry == null ? "" : entry.text();
    }

    public static boolean isEntryActive(UUID playerId, UUID planetId, String regionId) {
        final Entry entry = currentEntry(playerId);
        return entry != null && entry.planetId().equals(planetId) && entry.regionId().equals(regionId);
    }

    public static void clearEntry(UUID playerId) {
        ENTRIES.remove(playerId);
    }

    public static void clear(UUID playerId) {
        clearTracked(playerId);
        clearEntry(playerId);
    }

    private static Entry currentEntry(UUID playerId) {
        final Entry entry = ENTRIES.get(playerId);
        if (entry != null && System.currentTimeMillis() >= entry.expiresAt()) {
            ENTRIES.remove(playerId, entry);
            return null;
        }
        return entry;
    }

    private record Tracking(List<String> keys, List<Task> tasks, long startedAtMillis, int selectedIndex, int visiblePage) {}
    private record Entry(UUID planetId, String regionId, String text, long expiresAt) {}
}
