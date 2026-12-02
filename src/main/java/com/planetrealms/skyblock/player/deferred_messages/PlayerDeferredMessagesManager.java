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
        final Set<UUID> offlinePlayers = this.getOfflinePlayers(playerIds);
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
        this.addDeferredMessageToOfflinePlayers(
                members,
                msg,
                sound,
                expiresAt,
                type,
                enrichWithMemberPlanetId(planetId, metadata)
        );
    }

    /**
     * Removes any pending opposing deferred message matching {@code oppositeType} and {@code metadata}
     * for {@code recipientId}. If {@code recipientId} is currently offline and had no opposing message
     * cancelled, queues a new deferred message of {@code type}.
     *
     * <p>Runs asynchronously when invoked from the primary thread so removal and persistence
     * always execute sequentially off the main thread.
     */
    public void cancelOppositeOrAddDeferredMessageIfOffline(
            @NotNull UUID recipientId,
            @NotNull Component msg,
            @Nullable String sound,
            @Nullable Date expiresAt,
            @NotNull String type,
            @NotNull String oppositeType,
            @NotNull Map<String, String> metadata
    ) {
        final boolean offline = !INSTANCE.getPlayerManager().isOnline(recipientId);
        final String serializedMessage = MiniMessage.miniMessage().serialize(msg);
        final Map<String, String> immutableMetadata = Map.copyOf(metadata);

        INSTANCE.getTaskScheduler().ensureAsync(INSTANCE, () -> {
            final long removed = this.removeDeferredMessages(recipientId, oppositeType, immutableMetadata);
            if (offline && removed == 0) {
                this.persistDeferredMessagesNow(
                        List.of(recipientId),
                        serializedMessage,
                        sound,
                        expiresAt,
                        type,
                        immutableMetadata
                );
            }
        });
    }

    /**
     * Removes any pending planet-member deferred messages matching {@code oppositeType} and
     * {@code metadata} (scoped to {@code planetId}) across all recipients, and queues a new
     * planet-member deferred message only for currently offline members who did not have an
     * opposing message cancelled.
     *
     * <p>Runs asynchronously when invoked from the primary thread so removal and persistence
     * always execute sequentially off the main thread.
     */
    public void cancelOppositeOrAddDeferredMessageToOfflineMembers(
            @NotNull UUID planetId,
            @NotNull Set<UUID> members,
            @NotNull Component msg,
            @Nullable String sound,
            @Nullable Date expiresAt,
            @NotNull String type,
            @NotNull String oppositeType,
            @NotNull Map<String, String> metadata
    ) {
        final Set<UUID> offlineMembers = this.getOfflinePlayers(members);
        final String serializedMessage = MiniMessage.miniMessage().serialize(msg);
        final Map<String, String> enrichedMetadata = enrichWithMemberPlanetId(planetId, metadata);

        INSTANCE.getTaskScheduler().ensureAsync(INSTANCE, () -> {
            final Set<UUID> cancelledRecipients = this.removeDeferredMessagesReturningRecipients(
                    null,
                    oppositeType,
                    enrichedMetadata
            );
            final Set<UUID> recipientsToNotify = computeRemainingRecipients(offlineMembers, cancelledRecipients);
            this.persistDeferredMessagesNow(
                    recipientsToNotify,
                    serializedMessage,
                    sound,
                    expiresAt,
                    type,
                    enrichedMetadata
            );
        });
    }

    /**
     * Removes any pending planet-member deferred messages matching {@code typesToRemove} and
     * {@code metadata} (scoped to {@code planetId}) across all recipients, then queues a new
     * planet-member deferred message for all currently offline members.
     *
     * <p>Runs asynchronously when invoked from the primary thread so removal and persistence
     * always execute sequentially off the main thread.
     */
    public void replaceDeferredMessageForOfflineMembers(
            @NotNull UUID planetId,
            @NotNull Set<UUID> members,
            @NotNull Component msg,
            @Nullable String sound,
            @Nullable Date expiresAt,
            @NotNull String type,
            @NotNull Collection<String> typesToRemove,
            @NotNull Map<String, String> metadata
    ) {
        final Set<UUID> offlineMembers = this.getOfflinePlayers(members);
        final String serializedMessage = MiniMessage.miniMessage().serialize(msg);
        final Map<String, String> enrichedMetadata = enrichWithMemberPlanetId(planetId, metadata);
        final List<String> typesCopy = List.copyOf(typesToRemove);

        INSTANCE.getTaskScheduler().ensureAsync(INSTANCE, () -> {
            for (String typeToRemove : typesCopy) {
                this.removeDeferredMessages(null, typeToRemove, enrichedMetadata);
            }
            this.persistDeferredMessagesNow(
                    offlineMembers,
                    serializedMessage,
                    sound,
                    expiresAt,
                    type,
                    enrichedMetadata
            );
        });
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

        final long cacheRemoved = this.removeMatchingFromCache(recipientId, messageType, metadata, null);
        final long dbRemoved = this.buildQuery(recipientId, messageType, metadata)
                .delete(DELETE_OPTIONS)
                .getDeletedCount();

        DEBUG_LOGGER.debug(
                DebugSourceImpl.PLAYER_DEFERRED_MESSAGES,
                "Removed " + dbRemoved + " deferred messages from database for player " + recipientId +
                        " matching criteria."
        );

        if (cacheRemoved > 0)
            this.saveAction();

        return cacheRemoved > 0 ? cacheRemoved : dbRemoved;
    }

    /**
     * Removes all deferred messages matching the provided criteria from both cache and database,
     * returning the UUIDs of all recipients who had at least one message removed.
     *
     * @implSpec Should be called asynchronously to avoid blocking the main server thread.
     */
    public @NotNull Set<UUID> removeDeferredMessagesReturningRecipients(
            @Nullable UUID recipientId,
            @Nullable String messageType,
            @Nullable Map<String, String> metadata
    ) {
        if (Bukkit.isPrimaryThread()) {
            DEBUG_LOGGER.error(
                    DebugSourceImpl.PLAYER_DEFERRED_MESSAGES,
                    "removeDeferredMessagesReturningRecipients called from primary thread for player " + recipientId
            );
        }

        final Set<UUID> affectedRecipients = new HashSet<>();
        final long cacheRemoved = this.removeMatchingFromCache(recipientId, messageType, metadata, affectedRecipients);

        final List<DeferredMessage> dbMatches;
        try (var cursor = this.buildQuery(recipientId, messageType, metadata).iterator()) {
            dbMatches = cursor.toList();
        }

        long dbRemoved = 0;
        if (!dbMatches.isEmpty()) {
            final List<ObjectId> ids = dbMatches.stream()
                    .map(DeferredMessage::getObjectId)
                    .toList();
            dbRemoved = datastore.find(DeferredMessage.class)
                    .filter(Filters.in("_id", ids))
                    .delete(DELETE_OPTIONS)
                    .getDeletedCount();
            for (DeferredMessage match : dbMatches) {
                affectedRecipients.add(match.getPlayerId());
            }
        }

        DEBUG_LOGGER.debug(
                DebugSourceImpl.PLAYER_DEFERRED_MESSAGES,
                "Removed " + dbRemoved + " deferred messages from database for player " + recipientId +
                        " matching criteria."
        );

        if (cacheRemoved > 0)
            this.saveAction();

        return affectedRecipients;
    }

    private long removeMatchingFromCache(
            @Nullable UUID recipientId,
            @Nullable String messageType,
            @Nullable Map<String, String> metadata,
            @Nullable Set<UUID> affectedRecipients
    ) {
        long cacheRemoved = 0;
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
                if (affectedRecipients != null)
                    affectedRecipients.add(key);
                cacheRemoved++;
            }
        }

        if (cacheRemoved > 0) {
            DEBUG_LOGGER.debug(
                    DebugSourceImpl.PLAYER_DEFERRED_MESSAGES,
                    "Removed " + cacheRemoved + " deferred messages from cache for player " + recipientId +
                            " matching criteria."
            );
        }

        return cacheRemoved;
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

    private @NotNull Set<UUID> getOfflinePlayers(@NotNull Set<UUID> playerIds) {
        final Set<UUID> allOnlinePlayers = INSTANCE.getPlayerManager().getOnlinePlayers(true).values().stream()
                .flatMap(biMap -> biMap.keySet().stream())
                .collect(Collectors.toSet());

        final Set<UUID> offlinePlayers = new HashSet<>(playerIds);
        offlinePlayers.removeAll(allOnlinePlayers);
        return offlinePlayers;
    }

    private static @NotNull Map<String, String> enrichWithMemberPlanetId(
            @NotNull UUID planetId,
            @NotNull Map<String, String> metadata
    ) {
        final Map<String, String> enrichedMetadata = new HashMap<>(metadata);
        enrichedMetadata.put(DeferredMessageMetadataKeys.MEMBER_PLANET_ID, planetId.toString());
        return Map.copyOf(enrichedMetadata);
    }

    private @NotNull Query<DeferredMessage> buildQuery(
            @Nullable UUID recipientId,
            @Nullable String messageType,
            @Nullable Map<String, String> metadata
    ) {
        Query<DeferredMessage> query = datastore.find(DeferredMessage.class);

        if (recipientId != null)
            query = query.filter(Filters.eq("playerId", recipientId));

        if (messageType != null)
            query = query.filter(Filters.eq("type", messageType));

        if (metadata != null && !metadata.isEmpty())
            for (Map.Entry<String, String> entry : metadata.entrySet())
                query = query.filter(Filters.eq("metadata." + entry.getKey(), entry.getValue()));

        return query;
    }

    private void persistDeferredMessages(
            @NotNull Collection<UUID> recipientIds,
            @NotNull Component msg,
            @Nullable String sound,
            @Nullable Date expiresAt,
            @NotNull String type,
            @NotNull Map<String, String> metadata
    ) {
        final String serializedMessage = MiniMessage.miniMessage().serialize(msg);
        final Map<String, String> immutableMetadata = Map.copyOf(metadata);
        INSTANCE.getTaskScheduler().ensureAsync(INSTANCE, () ->
                this.persistDeferredMessagesNow(recipientIds, serializedMessage, sound, expiresAt, type, immutableMetadata)
        );
    }

    private void persistDeferredMessagesNow(
            @NotNull Collection<UUID> recipientIds,
            @NotNull String serializedMessage,
            @Nullable String sound,
            @Nullable Date expiresAt,
            @NotNull String type,
            @NotNull Map<String, String> immutableMetadata
    ) {
        if (recipientIds.isEmpty())
            return;

        for (UUID recipientId : recipientIds) {
            final DeferredMessage deferredMessage = new DeferredMessage(
                    new ObjectId(),
                    recipientId,
                    serializedMessage,
                    sound,
                    expiresAt,
                    type,
                    immutableMetadata
            );
            this.addValue(recipientId, deferredMessage, false);
        }
        this.saveAction();
    }

    static @NotNull Set<UUID> computeRemainingRecipients(
            @NotNull Set<UUID> offlineRecipients,
            @NotNull Set<UUID> cancelledRecipients
    ) {
        final Set<UUID> remaining = new HashSet<>(offlineRecipients);
        remaining.removeAll(cancelledRecipients);
        return remaining;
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
