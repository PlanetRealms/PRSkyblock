package com.planetrealms.skyblock.planet.region.hud;

import lombok.experimental.UtilityClass;

import java.util.List;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

/**
 * Read-only, immutable presentation snapshots for async PlaceholderAPI consumers.
 * Listeners update these on the Bukkit thread; HUD renderers never touch Bukkit
 * worlds, mutable planet data, or player selections.
 */
@UtilityClass
public class PlanetRegionHudState {
    private static final long ENTRY_DURATION_MILLIS = 6_000L;

    private static final ConcurrentMap<UUID, List<String>> TRACKED = new ConcurrentHashMap<>();
    private static final ConcurrentMap<UUID, Entry> ENTRIES = new ConcurrentHashMap<>();

    public static void updateTracked(UUID playerId, List<String> lines) {
        if (lines.isEmpty()) TRACKED.remove(playerId);
        else TRACKED.put(playerId, List.copyOf(lines));
    }

    public static void clearTracked(UUID playerId) {
        TRACKED.remove(playerId);
    }

    /** Slots are 1-based, matching the tracking permission tiers (1..10). */
    public static String trackedLine(UUID playerId, int slot) {
        if (slot < 1 || slot > 10) return "";
        final List<String> lines = TRACKED.get(playerId);
        return lines == null || slot > lines.size() ? "" : lines.get(slot - 1);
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

    private record Entry(UUID planetId, String regionId, String text, long expiresAt) {}
}
