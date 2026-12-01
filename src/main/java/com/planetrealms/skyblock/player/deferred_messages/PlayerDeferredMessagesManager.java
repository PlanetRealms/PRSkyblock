package com.planetrealms.skyblock.player.deferred_messages;

import com.planetrealms.commons.mongo.MongoDataMapListManager;
import com.planetrealms.morphia.Datastore;
import com.planetrealms.morphia.query.Query;
import com.planetrealms.morphia.query.filters.Filters;
import com.planetrealms.protocol.logging.DebugSourceImpl;
import com.planetrealms.toolkit.task.Tasks;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bson.types.ObjectId;
import org.bukkit.Bukkit;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

import static com.planetrealms.skyblock.PRSkyblock.DEBUG_LOGGER;
import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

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

    /**
     * Adds a deferred message for a single player if they are currently offline.
     */
    public void addDeferredMessageIfOffline(
            @NotNull UUID playerId,
            @NotNull Component msg,
            @Nullable String sound,
            @Nullable Date expiresAt,
            @NotNull String type,
            @NotNull Map<String, String> metadata
    ) {
        if (INSTANCE.getPlayerManager().isOnline(playerId))
            return;

        this.persistDeferredMessages(List.of(playerId), msg, sound, expiresAt, type, metadata);
    }

    /**
     * Adds a deferred message for all players in the provided set who are currently offline.
     */
    public void addDeferredMessageToOfflinePlayers(
            @NotNull Set<UUID> playerIds,
            @NotNull Component msg,
            @Nullable String sound,
            @Nullable Date expiresAt,
            @NotNull String type,
            @NotNull Map<String, String> metadata
    ) {
        final Set<UUID> allOnlinePlayers = INSTANCE.getPlayerManager().getOnlinePlayers(true).values().stream()
                .flatMap(biMap -> biMap.keySet().stream())
                .collect(Collectors.toSet());

        final Set<UUID> offlinePlayers = new HashSet<>(playerIds);
        offlinePlayers.removeAll(allOnlinePlayers);
        if (offlinePlayers.isEmpty())
            return;

        this.persistDeferredMessages(offlinePlayers, msg, sound, expiresAt, type, metadata);
    }

    /**
     * Adds a planet-member scoped deferred message for all offline members in the provided set.
     * Automatically tags the message with {@link DeferredMessageMetadataKeys#MEMBER_PLANET_ID}.
     */
    public void addDeferredMessageToOfflineMembers(
            @NotNull UUID planetId,
            @NotNull Set<UUID> members,
            @NotNull Component msg,
            @Nullable String sound,
            @Nullable Date expiresAt,
            @NotNull String type,
            @NotNull Map<String, String> metadata
    ) {
        final Map<String, String> enrichedMetadata = new HashMap<>(metadata);
        enrichedMetadata.put(DeferredMessageMetadataKeys.MEMBER_PLANET_ID, planetId.toString());
        this.addDeferredMessageToOfflinePlayers(members, msg, sound, expiresAt, type, enrichedMetadata);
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
     * @param recipientId The UUID of the player who received the messages (optional, null to match any player)
     * @param messageType The type of message to remove (optional, null to match any)
     * @param metadata    Key-value pairs that must ALL match in the message metadata (optional, null/empty to skip)
     * @return The number of messages removed
     * @implSpec Should be called asynchronously to avoid blocking the main server thread, especially if the player has many deferred messages.
     */
    public long removeDeferredMessages(
            @Nullable UUID recipientId,
            @Nullable String messageType,
            @Nullable Map<String, String> metadata
    ) {
        if (Bukkit.isPrimaryThread()) {
            DEBUG_LOGGER.error(
                    DebugSourceImpl.PLAYER_DEFERRED_MESSAGES,
                    "removeDeferredMessages called from primary thread for player " + recipientId
            );
        }

        boolean cacheUpdated = false;
        long totalRemoved = 0;

        // Update in-memory cache if loaded
        final List<UUID> targetKeys = recipientId != null
                ? List.of(recipientId)
                : List.copyOf(this.getMap().keySet());

        for (UUID key : targetKeys) {
            final List<DeferredMessage> messages = this.getFromCache(key);
            if (messages == null)
                continue;

            final List<DeferredMessage> toRemove = messages.stream()
                    .filter(msg -> matchesCriteria(msg, messageType, metadata))
                    .toList();

            for (DeferredMessage msg : toRemove) {
                this.removeFromCache(key, msg);
                totalRemoved++;
            }

            if (!toRemove.isEmpty())
                cacheUpdated = true;
        }

        if (cacheUpdated) {
            DEBUG_LOGGER.debug(
                    DebugSourceImpl.PLAYER_DEFERRED_MESSAGES,
                    "Removed " + totalRemoved + " deferred messages from cache for player " + recipientId +
                            " matching criteria."
            );
        }

        // Build database query with all provided filters
        Query<DeferredMessage> query = datastore.find(DeferredMessage.class);

        if (recipientId != null)
            query = query.filter(Filters.eq("playerId", recipientId));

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
     * Schedules asynchronous removal of all deferred messages matching the provided criteria.
     */
    public void removeDeferredMessagesAsync(
            @Nullable UUID recipientId,
            @Nullable String messageType,
            @Nullable Map<String, String> metadata) {
        INSTANCE.getTaskScheduler().schedule(Tasks.async(INSTANCE, _ ->
                this.removeDeferredMessages(recipientId, messageType, metadata)
        ));
    }

    /**
     * Asynchronously clears all planet-member scoped deferred messages for a player and planet.
     */
    public void clearPlanetMemberDeferredMessagesAsync(@NotNull UUID playerId, @NotNull UUID planetId) {
        this.removeDeferredMessagesAsync(
                playerId,
                null,
                Map.of(DeferredMessageMetadataKeys.MEMBER_PLANET_ID, planetId.toString())
        );
    }

    /**
     * Clears all planet-member scoped deferred messages for a planet across all players.
     * Must be called asynchronously.
     */
    public void clearAllPlanetMemberDeferredMessages(@NotNull UUID planetId) {
        this.removeDeferredMessages(
                null,
                null,
                Map.of(DeferredMessageMetadataKeys.MEMBER_PLANET_ID, planetId.toString())
        );
    }

    private void persistDeferredMessages(
            @NotNull Collection<UUID> recipientIds,
            @NotNull Component msg,
            @Nullable String sound,
            @Nullable Date expiresAt,
            @NotNull String type,
            @NotNull Map<String, String> metadata
    ) {
        final String message = MiniMessage.miniMessage().serialize(msg);
        final Map<String, String> immutableMetadata = Map.copyOf(metadata);
        final Runnable persist = () -> {
            for (UUID recipientId : recipientIds) {
                final DeferredMessage deferredMessage = new DeferredMessage(
                        new ObjectId(),
                        recipientId,
                        message,
                        sound,
                        expiresAt,
                        type,
                        immutableMetadata
                );
                this.addValue(recipientId, deferredMessage, false);
            }
            this.saveAction();
        };

        if (Bukkit.isPrimaryThread()) {
            INSTANCE.getTaskScheduler().schedule(Tasks.async(INSTANCE, _ -> persist.run()));
        } else {
            persist.run();
        }
    }

    /**
     * Helper method to check if a message matches all provided criteria
     */
    static boolean matchesCriteria(
            DeferredMessage msg,
            @Nullable String messageType,
            @Nullable Map<String, String> metadata) {

        // Check message type
        if (messageType != null && !messageType.equals(msg.getType()))
            return false;

        if (metadata == null || metadata.isEmpty())
            return true;

        final Map<String, String> msgMetadata = msg.getMetadata();

        // Check all metadata fields match
        return metadata.entrySet().stream()
                .allMatch(entry -> entry.getValue().equals(msgMetadata.get(entry.getKey())));
    }
}
