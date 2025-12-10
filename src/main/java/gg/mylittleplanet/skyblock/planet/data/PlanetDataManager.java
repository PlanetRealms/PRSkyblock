package gg.mylittleplanet.skyblock.planet.data;

import com.google.common.cache.CacheBuilder;
import com.mongodb.client.model.ReturnDocument;
import gg.mylittleplanet.commons.mongo.MongoDataMapManager;
import gg.mylittleplanet.commons.utils.ColorUtils;
import gg.mylittleplanet.morphia.Datastore;
import gg.mylittleplanet.morphia.ModifyOptions;
import gg.mylittleplanet.morphia.query.FindOptions;
import gg.mylittleplanet.morphia.query.MorphiaCursor;
import gg.mylittleplanet.morphia.query.filters.Filters;
import gg.mylittleplanet.morphia.query.updates.UpdateOperators;
import gg.mylittleplanet.skyblock.config.MLPMessages;
import gg.mylittleplanet.skyblock.planet.exception.PlanetLockedException;
import gg.mylittleplanet.toolkit.task.Tasks;
import lombok.Getter;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.Unmodifiable;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.logging.Level;
import java.util.stream.Collectors;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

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
                Tasks.timerAsync(INSTANCE, 600, 600, ctx ->
                        this.getValues().forEach(this::saveValue)
                )
        );
    }

    /**
     * Retrieves all planets that involve a specific player. The player is either a member or the owner of the planet.
     *
     * @param playerId The UUID of the player to check.
     * @return A set of PlanetData objects that involve the specified player.
     */
    @Unmodifiable
    public @NotNull Set<@NotNull PlanetData> getLoadedPlanetsInvolvingPlayer(@NotNull UUID playerId) {
        return this.getValues().stream()
                .filter(planet -> planet.getMembersUUIDs(true).contains(playerId))
                .collect(Collectors.toUnmodifiableSet());
    }

    /**
     * Gets the planet data from an ID. If the planet data is null, it'll send an error message to the sender.
     * @param sender Sender to use
     * @param planetId Planet ID to look for
     * @param cache Whether it should be cached or not
     * @return Planet data if found, null otherwise
     */
    public @Nullable PlanetData getWithMessage(@NotNull CommandSender sender, @NotNull UUID planetId, boolean cache) {
        final PlanetData planetData = this.get(planetId, cache);
        if (planetData == null) {
            sender.sendMessage(ColorUtils.color(MLPMessages.PLANET_NOT_CREATED.get()));
            if (sender instanceof Player player)
                INSTANCE.getSounds().get("planet-not-created").play(player);
        }
        return planetData;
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
            INSTANCE.getLogger().log(Level.WARNING,
                    "Error acquiring lock for planet " + planetId + " by server " + serverId +
                            ". It may be locked by another server already.",
                    e
            );
            throw new PlanetLockedException(planetId);
        }
    }

    /**
     * Gets the planet leaderboard.
     * @return PlanetData, with limited data available.
     * @implNote This uses a projection, so only ID, points and members are available in the PlanetData that is returned.
     */
    public @NotNull List<@NotNull PlanetData> getPlanetLeaderboard() {
        try (MorphiaCursor<PlanetData> iterator = this.getDatastore().find(
                        PlanetData.class,
                        new FindOptions()
                                .projection()
                                .include("points", "members"))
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
            INSTANCE.getLogger().log(Level.SEVERE,
                    "Failed to load map from Morphia for " + this.getEntityClass().getSimpleName(), e);
            return List.of();
        }
    }

    /**
     * Loads the map for planet IDs to tag from database.
     */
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

    /**
     * Get a planet tag from a planet ID.
     * @param planetId Planet ID
     * @return Tag if it exists, null otherwise
     */
    public @Nullable String getPlanetTagByPlanetId(@NotNull UUID planetId) {
        if (!this.planetIdToTag.containsKey(planetId))
            return null;

        return this.planetIdToTag.get(planetId);
    }
}