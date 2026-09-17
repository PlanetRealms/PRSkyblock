package com.planetrealms.skyblock.player.deferred_messages;

import com.planetrealms.commons.mongo.MongoDataMapListManager;
import com.planetrealms.morphia.Datastore;
import com.planetrealms.morphia.query.Query;
import com.planetrealms.morphia.query.filters.Filters;
import com.planetrealms.protocol.logging.DebugSourceImpl;
import org.bukkit.Bukkit;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import static com.planetrealms.skyblock.PRSkyblock.DEBUG_LOGGER;

// FIXME if player gets kicked as a member or the planet just changes for him while he's offline, all deferred messages with that planetId need to be cleared for him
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
     * Adds a deferred message for the specified player.
     *
     * @param key             The UUID of the player to receive the message
     * @param value           The DeferredMessage to add
     * @param saveImmediately If true, saves the data to the database immediately after adding
     * @return True if the message was added successfully, false otherwise
     * @implNote Do note that if saveImmediately is true the save will be done on the same thread that called this method.
     * So be careful to not call this from the main server thread to avoid potential lag.
     * Also, the in-memory cache will be cleared after saving.
     */
    public boolean addValue(@NotNull UUID key, @NotNull DeferredMessage value, boolean saveImmediately) {
        if (Bukkit.isPrimaryThread()) {
            DEBUG_LOGGER.error(
                    DebugSourceImpl.PLAYER_DEFERRED_MESSAGES,
                    "addValue called from primary thread for player " + key
            );
        }
        final var result = super.addValue(key, value);
        DEBUG_LOGGER.debug(
                DebugSourceImpl.PLAYER_DEFERRED_MESSAGES,
                "Added deferred message for player " + key + ": " + value + ". Save immediately: " + saveImmediately +
                        ". Result: " + result
        );
        if (result && saveImmediately)
            this.saveAction();

        return result;
    }

    /**
     * Adds a deferred message for the specified player and saves immediately.
     *
     * @param key   The UUID of the player to receive the message
     * @param value The DeferredMessage to add
     * @return True if the message was added successfully, false otherwise
     * @see #addValue(UUID, DeferredMessage, boolean)
     */
    @Override
    public boolean addValue(@NotNull UUID key, @NotNull DeferredMessage value) {
        return this.addValue(key, value, true);
    }

    @Override
    public boolean saveAction() {
        final var result = super.saveAction();
        DEBUG_LOGGER.debug(
                DebugSourceImpl.PLAYER_DEFERRED_MESSAGES,
                "Saved deferred messages (keys: " + this.getMap().size() + "). Result: " + result
        );
        if (result)
            // we don't need to have it in memory after saving like other data managers
            this.clear();
        return result;
    }

    /**
     * Removes all deferred messages matching the provided criteria from both cache and database.
     *
     * @param recipientId The UUID of the player who received the messages
     * @param messageType The type of message to remove (optional, null to match any)
     * @param metadata    Key-value pairs that must ALL match in the message metadata (optional, null/empty to skip)
     * @return The number of messages removed
     * @implSpec Should be called asynchronously to avoid blocking the main server thread, especially if the player has many deferred messages.
     */
    public long removeDeferredMessages(
            @NotNull UUID recipientId,
            @Nullable String messageType,
            @Nullable Map<String, String> metadata) {
        if (Bukkit.isPrimaryThread()) {
            DEBUG_LOGGER.error(
                    DebugSourceImpl.PLAYER_DEFERRED_MESSAGES,
                    "removeDeferredMessages called from primary thread for player " + recipientId
            );
        }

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

            DEBUG_LOGGER.debug(
                    DebugSourceImpl.PLAYER_DEFERRED_MESSAGES,
                    "Removed " + toRemove.size() + " deferred messages from cache for player " + recipientId +
                            " matching criteria. Total removed so far: " + totalRemoved
            );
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

        DEBUG_LOGGER.debug(
                DebugSourceImpl.PLAYER_DEFERRED_MESSAGES,
                "Removed " + dbRemoved + " deferred messages from database for player " + recipientId +
                        " matching criteria."
        );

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
