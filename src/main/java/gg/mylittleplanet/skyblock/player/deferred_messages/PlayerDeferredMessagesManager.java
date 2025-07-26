package gg.mylittleplanet.skyblock.player.deferred_messages;

import gg.mylittleplanet.morphia.query.filters.Filters;
import gg.mylittleplanet.morphia.Datastore;
import gg.mylittleplanet.toolkit.mongo.MongoDataMapListManager;
import org.bukkit.plugin.java.JavaPlugin;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class PlayerDeferredMessagesManager extends MongoDataMapListManager<UUID, DeferredMessage> {

    public PlayerDeferredMessagesManager(@NotNull JavaPlugin plugin, @NotNull Datastore datastore) {
        super(
                new ConcurrentHashMap<>(),
                plugin,
                datastore,
                DeferredMessage.class,
                "playerId",
                uuid -> uuid // UUID is already the Morphia @Id
        );
    }

    @Override
    public void scheduleSaving(@NotNull Runnable saveAction) {
        // no scheduled saving. We save manually;
    }

    @Override
    protected @NotNull UUID extractKeyFromValue(@NotNull DeferredMessage value) {
        return value.getPlayerId();
    }

    /**
     * Removes all planet invite deferred messages for a specific recipient and planet ID directly from the database.
     * This will update both the cache (if loaded) and the database in a single operation.
     *
     * @param recipientId The UUID of the player who received the invite
     * @param planetId The UUID of the planet for which the invite was sent
     * @return The number of messages removed
     */
    public long removePlanetInviteMessages(@NotNull UUID recipientId, @NotNull UUID planetId) {
        boolean cacheUpdated = false;
        long totalRemoved = 0;

        // First update the in-memory cache if it's loaded
        final List<DeferredMessage> messages = this.getFromCache(recipientId);
        if (messages != null) {
            final List<DeferredMessage> toRemove = messages.stream()
                    .filter(msg ->
                            "planet_invite".equals(msg.getType()) &&
                                    planetId.toString().equals(msg.getMetadata().get("planetId")))
                    .toList();

            for (DeferredMessage msg : toRemove) {
                this.removeFromCache(recipientId, msg);
                totalRemoved++;
            }

            cacheUpdated = !toRemove.isEmpty();
        }

        // Then remove from the database using a direct query
        final long dbRemoved = datastore.find(DeferredMessage.class)
                .filter(
                        Filters.eq("playerId", recipientId),
                        Filters.eq("type", "planet_invite"),
                        Filters.eq("metadata.planetId", planetId.toString())
                )
                .delete(DELETE_OPTIONS)
                .getDeletedCount();

        // If we updated the cache, save those changes
        if (cacheUpdated)
            this.saveAction();

        // Return the total number removed (either from cache or db)
        return totalRemoved > 0 ? totalRemoved : dbRemoved;
    }
}
