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
        TRACKED.compute(playerId, (ignored, previous) -> new Tracking(
                stableKeys,
                stableTasks,
                previous != null && previous.keys().equals(stableKeys)
                        ? previous.startedAtMillis()
                        : System.currentTimeMillis()
        ));
    }

    public static void clearTracked(UUID playerId) {
        TRACKED.remove(playerId);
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
        final int index = rotationIndex(
                System.currentTimeMillis() - tracking.startedAtMillis(),
                tracking.tasks().size()
        );
        return indicator(index, tracking.tasks().size());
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
        return tracking.tasks().get(rotationIndex(
                System.currentTimeMillis() - tracking.startedAtMillis(),
                tracking.tasks().size()
        ));
    }

    static int rotationIndex(long elapsedMillis, int count) {
        return (int) ((Math.max(0L, elapsedMillis) / ROTATION_MILLIS) % count);
    }

    static String indicator(int index, int count) {
        if (count == 1 || count > 5) return (index + 1) + "/" + count;

        final StringBuilder dots = new StringBuilder();
        for (int i = 0; i < count; i++) {
            if (i > 0) dots.append(' ');
            dots.append(i == index ? '●' : '○');
        }
        return dots.append("  ").append(index + 1).append('/').append(count).toString();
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

    private record Tracking(List<String> keys, List<Task> tasks, long startedAtMillis) {}
    private record Entry(UUID planetId, String regionId, String text, long expiresAt) {}
}
