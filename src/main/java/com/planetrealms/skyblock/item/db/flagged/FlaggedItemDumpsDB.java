package com.planetrealms.skyblock.item.db.flagged;

import com.planetrealms.morphia.Datastore;
import com.planetrealms.morphia.query.filters.Filters;
import com.planetrealms.protocol.logging.DebugSourceImpl;
import lombok.RequiredArgsConstructor;
import org.bson.types.ObjectId;
import org.bukkit.Bukkit;
import org.jetbrains.annotations.NotNullByDefault;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.UUID;

import static com.planetrealms.skyblock.PRSkyblock.DEBUG_LOGGER;

@RequiredArgsConstructor
@NotNullByDefault
public class FlaggedItemDumpsDB {
    private final Datastore datastore;

    public void saveSync(FlaggedItemDump dump) {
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
    public List<FlaggedItemDump> findPlayerDumpsSync(UUID playerId) {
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
    
    public @Nullable FlaggedItemDump findByDumpIdSync(ObjectId dumpId) {
        if (Bukkit.isPrimaryThread())
            DEBUG_LOGGER.error(
                    DebugSourceImpl.ITEM_DB,
                    "findByDumpId called on main thread for dumpId: " + dumpId + ". This can cause lag spikes. Consider running this asynchronously."
            );

        return datastore.find(FlaggedItemDump.class)
                .filter(Filters.eq("_id", dumpId))
                .first();
    }
    
    public void deleteSync(FlaggedItemDump dump) {
        if (Bukkit.isPrimaryThread())
            DEBUG_LOGGER.error(
                    DebugSourceImpl.ITEM_DB,
                    "delete called on main thread for trackedItemId: " + dump.getTrackedItemId() + ". This can cause lag spikes. Consider running this asynchronously."
            );

        datastore.delete(dump);
    }
}
