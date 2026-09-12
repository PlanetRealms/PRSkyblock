package com.planetrealms.skyblock.item.db.flagged;

import com.planetrealms.morphia.Datastore;
import com.planetrealms.morphia.query.filters.Filters;
import com.planetrealms.protocol.logging.DebugSourceImpl;
import lombok.RequiredArgsConstructor;
import org.bukkit.Bukkit;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.UUID;

import static com.planetrealms.skyblock.PRSkyblock.DEBUG_LOGGER;

@RequiredArgsConstructor
public class FlaggedItemDumpsDB {
    private final @NotNull Datastore datastore;

    public void saveSync(@NotNull FlaggedItemDump dump) {
        if (Bukkit.isPrimaryThread())
            if (Bukkit.isPrimaryThread())
                DEBUG_LOGGER.error(
                        DebugSourceImpl.ITEM_DB,
                        "save called on main thread for trackedItemId: " + dump.getTrackedItemId() + ". This can cause lag spikes. Consider running this asynchronously."
                );

        datastore.save(dump);
    }

    /**
     * Finds all flagged item dumps for a given player ID.
     *
     * @param playerId The UUID of the player whose flagged item dumps are to be retrieved.
     * @return A list of FlaggedItemDump objects associated with the specified player ID.
     */
    public @NotNull List<@NotNull FlaggedItemDump> findPlayerDumpsSync(@NotNull UUID playerId) {
        if (Bukkit.isPrimaryThread())
            DEBUG_LOGGER.error(
                    DebugSourceImpl.ITEM_DB,
                    "findByTrackedItemsOfPlayer called on main thread for playerId: " + playerId + ". This can cause lag spikes. Consider running this asynchronously."
            );

        try (var cursor = datastore.find(FlaggedItemDump.class)
                .filter(Filters.eq("playerId", playerId))
                .iterator()
        ) {
            return cursor.toList();
        }
    }
    
    public @Nullable FlaggedItemDump findByTrackedItemIdSync(@NotNull String trackedItemId) {
        if (Bukkit.isPrimaryThread())
            DEBUG_LOGGER.error(
                    DebugSourceImpl.ITEM_DB,
                    "findByTrackedItemId called on main thread for trackedItemId: " + trackedItemId + ". This can cause lag spikes. Consider running this asynchronously."
            );

        return datastore.find(FlaggedItemDump.class)
                // FIXME test if this is fine becuase we are checking ObjectId against string
                .filter(Filters.eq("trackedItemId", trackedItemId))
                .first();
    }
    
    public void deleteSync(@NotNull FlaggedItemDump dump) {
        if (Bukkit.isPrimaryThread())
            DEBUG_LOGGER.error(
                    DebugSourceImpl.ITEM_DB,
                    "delete called on main thread for trackedItemId: " + dump.getTrackedItemId() + ". This can cause lag spikes. Consider running this asynchronously."
            );

        datastore.delete(dump);
    }
}
