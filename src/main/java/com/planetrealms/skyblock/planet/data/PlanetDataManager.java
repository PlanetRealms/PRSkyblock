package com.planetrealms.skyblock.planet.data;

import com.google.common.cache.CacheBuilder;
import com.mongodb.client.model.ReturnDocument;
import com.planetrealms.commons.mongo.MongoDataMapManager;
import com.planetrealms.morphia.Datastore;
import com.planetrealms.morphia.ModifyOptions;
import com.planetrealms.morphia.query.FindOptions;
import com.planetrealms.morphia.query.MorphiaCursor;
import com.planetrealms.morphia.query.filters.Filters;
import com.planetrealms.morphia.query.updates.UpdateOperators;
import com.planetrealms.protocol.logging.DebugSourceImpl;
import com.planetrealms.skyblock.planet.exception.PlanetLockedException;
import com.planetrealms.skyblock.planet.remote.communication.tag.PlanetSetPlanetTagNotification;
import com.planetrealms.toolkit.task.Tasks;
import lombok.Getter;
import org.bukkit.Bukkit;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

import static com.planetrealms.skyblock.PRSkyblock.DEBUG_LOGGER;
import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

/**
 * MongoDB-backed manager for PlanetData entities using Morphia.
 */
@Getter
public class PlanetDataManager extends MongoDataMapManager<UUID, PlanetData> {
    private final @NotNull Map<@NotNull UUID, @NotNull String> planetIdToTag = new ConcurrentHashMap<>();

    public PlanetDataManager(@NotNull Datastore datastore) {
        super(
                CacheBuilder.newBuilder().build(),
                datastore,
                PlanetData.class,
                uuid -> uuid // UUID is already the Morphia @Id
        );
    }

    @Override
    protected @NotNull UUID extractKeyFromValue(@NotNull PlanetData value) {
        return value.getPlanetId();
    }

    @Override
    public void scheduleSaving(@NotNull Runnable saveAction) {
        INSTANCE.getTaskScheduler().schedule(
                Tasks.timerAsync(INSTANCE, 600, 600, _ ->
                        this.getValues().forEach(this::saveValue)
                )
        );
    }

    /**
     * Removes a player from another planet on the server responsible for
     * that planet. A missing planet is already clean and may be retried safely.
     */
    public boolean removeMember(@NotNull UUID planetId, @NotNull UUID playerId) {
        final PlanetData data = this.get(planetId, false);
        if (data == null) {
            INSTANCE.getPlayerDeferredMessagesManager().clearPlanetMemberDeferredMessagesAsync(playerId, planetId);
            return true;
        }

        data.removeMember(playerId);
        data.removeSavedPlayerLocation(playerId);
        final boolean saved = this.saveValue(data);
        if (saved)
            INSTANCE.getPlayerDeferredMessagesManager().clearPlanetMemberDeferredMessagesAsync(playerId, planetId);
        return saved;
    }

    /**
     * Retrieves the PlanetData for the specified planet ID, ensuring that it is safely loaded and locked for the current server.
     * This is done to prevent concurrent loading by multiple servers.
     *
     * @param planetId The UUID of the planet to retrieve.
     * @param cache    Whether to cache the loaded PlanetData.
     * @return The PlanetData if found and successfully locked, or null if not found or marked as deleted.
     * @throws PlanetLockedException If the planet is locked by another server or if an error occurs during the operation.
     */
    public @Nullable PlanetData getSafely(@NotNull UUID planetId, boolean cache) throws PlanetLockedException {
        // if the planet is marked as deleted, return null immediately
        if (this.deletedKeys.contains(planetId))
            return null;

        // Check cache first
        if (this.has(planetId))
            return this.getFromCache(planetId);

        final String serverId = INSTANCE.getServerId();
        final PlanetData planetData = this.acquireLockedValue(planetId, serverId);

        if (planetData != null && cache)
            this.add(planetId, planetData);

        return planetData;
    }

    /**
     * Attempts to acquire a lock on the specified planet for the given server.
     * If the planet is already locked by another server, a PlanetLockedException is thrown.
     * This is made so if two servers try to load the same planet at the same time, one will fail.
     * And the other one will then be able to claim (lock) it for itself.
     *
     * @param planetId The UUID of the planet to lock.
     * @param serverId The ID of the server attempting to acquire the lock.
     * @return The PlanetData if the lock was successfully acquired, or null if it was not found.
     * @throws PlanetLockedException If the planet is locked by another server or if an error occurs during the operation.
     */
    public @Nullable PlanetData acquireLockedValue(@NotNull UUID planetId, @NotNull String serverId) throws PlanetLockedException {
        try {
            var query = this.getDatastore()
                    .find(PlanetData.class)
                    .filter(
                            Filters.eq("planetId", planetId),
                            Filters.or(
                                    Filters.eq("lockedBy", null),
                                    Filters.eq("lockedBy", serverId)
                            )
                    );

            var options = new ModifyOptions()
                    .returnDocument(ReturnDocument.AFTER);

            return query
                    .modify(
                            options,
                            UpdateOperators.set("lockedBy", serverId)
                    );
        } catch (Exception e) {
            DEBUG_LOGGER.error(
                    DebugSourceImpl.PLANET_DATA,
                    "Error acquiring lock for planet " + planetId + " by server " + serverId +
                            ". It may be locked by another server already.",
                    e
            );
            throw new PlanetLockedException(planetId);
        }
    }

    public @NotNull List<@NotNull PlanetData> getPlanetLeaderboardSync() {
        if (Bukkit.isPrimaryThread())
            throw new IllegalStateException("Planet leaderboard projections must run off the main thread");

        try (MorphiaCursor<PlanetData> iterator = this.getDatastore().find(
                        PlanetData.class,
                        new FindOptions()
                                .projection()
                                .include("points", "members")
                )
                .iterator()) {
            return iterator.toList();
        }
    }

    /**
     * Loads all database values.
     *
     * @return list of planets
     */
    public @NotNull List<@NotNull PlanetData> getAllPlanets() {
        final List<PlanetData> dataList = new ArrayList<>();
        try (MorphiaCursor<PlanetData> loaded = this.getDatastore().find(PlanetData.class).iterator()) {
            while (loaded.hasNext()) {
                final PlanetData value = loaded.next();

                dataList.add(value);
            }

            return dataList;
        } catch (Exception e) {
            DEBUG_LOGGER.error(
                    DebugSourceImpl.PLANET_DATA,
                    "Failed to load map from Morphia for " + this.getEntityClass().getSimpleName(),
                    e
            );
            return List.of();
        }
    }

    public void loadPlanetIdToTagMap() {
        // Extract planet IDs and it's tags from the database
        final Map<UUID, String> idToTag = this.extractValueFromDB("planetTag", String.class)
                .entrySet()
                .stream()
                .filter(entry -> entry.getValue() != null)
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        Map.Entry::getValue
                ));

        this.planetIdToTag.clear();
        planetIdToTag.putAll(idToTag);

        logger.info("Loaded " + planetIdToTag.size() + " planet ID to tag mappings from the database.");
    }

    public @Nullable String getPlanetTagByPlanetId(@NotNull UUID planetId) {
        if (!this.planetIdToTag.containsKey(planetId))
            return null;

        return this.planetIdToTag.get(planetId);
    }

    public void setCachedPlanetTag(@NotNull UUID planetId, @Nullable String tag) {
        if (tag != null)
            this.planetIdToTag.put(planetId, tag);
        else
            this.planetIdToTag.remove(planetId);
    }

    /**
     * Must run off the main thread. Return true only once the database write has
     * succeeded; the caller must not acknowledge a forwarded request earlier.
     */
    public boolean setPlanetTagPersisted(
            @NotNull PlanetData planetData,
            @Nullable String tag
    ) {
        if (Bukkit.isPrimaryThread())
            throw new IllegalStateException("Planet tag persistence must run off the main thread");

        final UUID planetId = planetData.getPlanetId();
        final String previousTag = planetData.getPlanetTag();
        planetData.setPlanetTag(tag);

        if (!this.saveValue(planetData)) {
            // Restore the in-memory planet on a failed persistence attempt.
            planetData.setPlanetTag(previousTag);
            return false;
        }

        this.setCachedPlanetTag(planetId, tag);
        INSTANCE.getCommunicator().broadcast(
                new PlanetSetPlanetTagNotification(planetId, tag)
        );
        return true;
    }
}
