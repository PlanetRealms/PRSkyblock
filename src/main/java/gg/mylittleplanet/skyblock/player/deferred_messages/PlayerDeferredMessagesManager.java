package gg.mylittleplanet.skyblock.player.deferred_messages;

import gg.mylittleplanet.commons.mongo.MongoDataMapListManager;
import gg.mylittleplanet.morphia.Datastore;
import gg.mylittleplanet.morphia.query.Query;
import gg.mylittleplanet.morphia.query.filters.Filters;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class PlayerDeferredMessagesManager extends MongoDataMapListManager<UUID, DeferredMessage> {

    public PlayerDeferredMessagesManager(@NotNull Datastore datastore) {
        super(
                new ConcurrentHashMap<>(),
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
     * Removes all deferred messages matching the provided criteria from both cache and database.
     *
     * @param recipientId The UUID of the player who received the messages
     * @param messageType The type of message to remove (optional, null to match any)
     * @param metadata    Key-value pairs that must ALL match in the message metadata (optional, null/empty to skip)
     * @return The number of messages removed
     */
    public long removeDeferredMessages(
            @NotNull UUID recipientId,
            @Nullable String messageType,
            @Nullable Map<String, String> metadata) {
        boolean cacheUpdated = false;
        long totalRemoved = 0;

        // Update in-memory cache if loaded
        final List<DeferredMessage> messages = this.getFromCache(recipientId);
        if (messages != null) {
            final List<DeferredMessage> toRemove = messages.stream()
                    .filter(msg -> matchesCriteria(msg, messageType, metadata))
                    .toList();

            for (DeferredMessage msg : toRemove) {
                this.removeFromCache(recipientId, msg);
                totalRemoved++;
            }
            cacheUpdated = !toRemove.isEmpty();
        }

        // Build database query with all provided filters
        Query<DeferredMessage> query = datastore.find(DeferredMessage.class)
                .filter(Filters.eq("playerId", recipientId));

        if (messageType != null)
            query = query.filter(Filters.eq("type", messageType));

        if (metadata != null && !metadata.isEmpty())
            for (Map.Entry<String, String> entry : metadata.entrySet())
                query = query.filter(Filters.eq("metadata." + entry.getKey(), entry.getValue()));

        final long dbRemoved = query.delete(DELETE_OPTIONS).getDeletedCount();

        if (cacheUpdated)
            this.saveAction();

        return totalRemoved > 0 ? totalRemoved : dbRemoved;
    }

    /**
     * Helper method to check if a message matches all provided criteria
     */
    private boolean matchesCriteria(
            DeferredMessage msg,
            @Nullable String messageType,
            @Nullable Map<String, String> metadata) {

        // Check message type
        if (messageType != null && !messageType.equals(msg.getType()))
            return false;

        if (metadata == null || metadata.isEmpty())
            return true;

        // Check all metadata fields match
        return metadata.entrySet().stream()
                .allMatch(entry -> entry.getValue().equals(msg.getMetadata().get(entry.getKey())));
    }
}
