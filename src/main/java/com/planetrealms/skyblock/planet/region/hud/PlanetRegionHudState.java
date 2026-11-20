package com.planetrealms.skyblock.planet.region.hud;

import lombok.experimental.UtilityClass;

import java.util.List;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

/**
 * Immutable presentation snapshots for PlaceholderAPI/BetterHud readers.
 * Bukkit listeners update these on the primary thread; placeholders never
 * inspect worlds, live planet data or mutable player selections.
 */
@UtilityClass
public class PlanetRegionHudState {
    private static final long ENTRY_DURATION_MILLIS = 6_000L;
    private static final long ROTATION_MILLIS = 4_000L;

    private static final ConcurrentMap<UUID, Tracking> TRACKED = new ConcurrentHashMap<>();
    private static final ConcurrentMap<UUID, Entry> ENTRIES = new ConcurrentHashMap<>();

    /**
     * Preserve the carousel phase while progress values change. Only a change
     * to the ordered *selection keys* should restart it at the first objective.
     */
    public static void updateTracked(UUID playerId, List<String> keys, List<String> lines) {
        if (keys.size() != lines.size())
            throw new IllegalArgumentException("Tracking keys and lines must have the same size");
        if (keys.isEmpty()) {
            TRACKED.remove(playerId);
            return;
        }

        final List<String> stableKeys = List.copyOf(keys);
        final List<String> stableLines = List.copyOf(lines);
        TRACKED.compute(playerId, (ignored, previous) -> new Tracking(
                stableKeys,
                stableLines,
                previous != null && previous.keys().equals(stableKeys)
                        ? previous.startedAtMillis()
                        : System.currentTimeMillis()
        ));
    }

    public static void clearTracked(UUID playerId) {
        TRACKED.remove(playerId);
    }

    /** Legacy numbered slots remain available to older HUD configurations. */
    public static String trackedLine(UUID playerId, int slot) {
        if (slot < 1 || slot > 10) return "";
        final Tracking tracking = TRACKED.get(playerId);
        return tracking == null || slot > tracking.lines().size()
                ? "" : tracking.lines().get(slot - 1);
    }

    /** One objective at a time; entry announcements temporarily take priority. */
    public static String currentTrackedLine(UUID playerId) {
        if (currentEntry(playerId) != null) return "";
        final Tracking tracking = TRACKED.get(playerId);
        if (tracking == null) return "";
        return tracking.lines().get(rotationIndex(
                System.currentTimeMillis() - tracking.startedAtMillis(),
                tracking.lines().size()
        ));
    }

    public static String trackingIndicator(UUID playerId) {
        if (currentEntry(playerId) != null) return "";
        final Tracking tracking = TRACKED.get(playerId);
        if (tracking == null) return "";
        final int index = rotationIndex(
                System.currentTimeMillis() - tracking.startedAtMillis(),
                tracking.lines().size()
        );
        return indicator(index, tracking.lines().size());
    }

    /** Exposed to package-local tests; callers ensure count is positive. */
    static int rotationIndex(long elapsedMillis, int count) {
        return (int) ((Math.max(0L, elapsedMillis) / ROTATION_MILLIS) % count);
    }

    /** Dots for small lists; a compact number for six to ten objectives. */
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

    private record Tracking(List<String> keys, List<String> lines, long startedAtMillis) {}
    private record Entry(UUID planetId, String regionId, String text, long expiresAt) {}
}
