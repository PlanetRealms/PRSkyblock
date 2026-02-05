package gg.mylittleplanet.skyblock.planet.invite;

import gg.mylittleplanet.commons.mongo.MongoDataMapListManager;
import gg.mylittleplanet.morphia.Datastore;
import gg.mylittleplanet.morphia.query.MorphiaCursor;
import gg.mylittleplanet.morphia.query.filters.Filters;
import gg.mylittleplanet.protocol.DebugSourceImpl;
import gg.mylittleplanet.skyblock.planet.PlanetManager;
import gg.mylittleplanet.skyblock.planet.data.PlanetDataManager;
import gg.mylittleplanet.toolkit.task.Tasks;
import org.jetbrains.annotations.NotNull;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

import static gg.mylittleplanet.skyblock.MLPSkyblock.DEBUG_LOGGER;
import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

/**
 * MongoDB-backed manager for PlanetInvites entities using Morphia.
 * Stores invites in a map where the key is the planet ID and the value is a list of PlanetInvite objects.
 */
public class PlanetInvitesManager extends MongoDataMapListManager<UUID, PlanetInvite> {
    private final PlanetDataManager planetDataManager = INSTANCE.getPlanetDataManager();

    public PlanetInvitesManager(@NotNull Datastore datastore) {
        super(
                new ConcurrentHashMap<>(),
                datastore,
                PlanetInvite.class,
                "planetId",
                uuid -> uuid // UUID is already the Morphia @Id
        );

        this.runExpireTask();
    }

    /**
     * Schedules a task to periodically check for expired invites and remove them from the database.
     */
    private void runExpireTask() {
        INSTANCE.getTaskScheduler().schedule(Tasks.timerAsync(INSTANCE, 0L, 20L, ctx -> {
            final Map<UUID, List<PlanetInvite>> expiredInvites = new HashMap<>();

            // Iterate through all cached invites and check for expiration
            this.getMap().forEach((key, value) -> value.stream()
                    .filter(PlanetInvite::isExpired)
                    .forEach(planetInvite -> expiredInvites.computeIfAbsent(
                                    planetInvite.getPlanetId(),
                                    k -> new ArrayList<>()
                            ).add(planetInvite)
                    ));

            // Remove expired invites from the database
            if (!expiredInvites.isEmpty()) {
                expiredInvites.forEach((key, value) -> {
                            value.forEach(planetInvite -> this.removeValue(key, planetInvite));
                            /*
                            when the invite expires, we need to notify other servers so they update their
                            remote planet data with new invited members list
                            */
                    if (planetDataManager.has(key)) {
                                final var planetData = planetDataManager.get(key);
                                DEBUG_LOGGER.debug(
                                        DebugSourceImpl.PLANET_INVITE,
                                        "Removing expired invites for planet " + key + ": " + value.size() + " invites and posting remote change."
                                );
                                planetData.postRemoteChange();
                            }
                        }
                );
            }

            this.saveAction();
        }));
    }

    @Override
    protected @NotNull UUID extractKeyFromValue(@NotNull PlanetInvite value) {
        return value.getPlanetId();
    }

    @Override
    public void scheduleSaving(@NotNull Runnable saveAction) {
        // all saves are done manually
    }

    /**
     * Common method to load invites filtered by a specific field and value.
     *
     * @param fieldName  The name of the field to filter by
     * @param fieldValue The value to filter for
     * @return a new List of PlanetInvite objects matching the filter
     */
    private @NotNull List<@NotNull PlanetInvite> loadInvitesByField(@NotNull String fieldName, @NotNull UUID fieldValue) {
        final List<PlanetInvite> invites = new ArrayList<>();

        try (MorphiaCursor<PlanetInvite> cursor = datastore.find(entityClass)
                .filter(Filters.eq(fieldName, fieldValue))
                .iterator()) {

            // Collect all invites from the cursor
            while (cursor.hasNext()) {
                final PlanetInvite invite = cursor.next();
                invites.add(invite);

                // Update our cache
                final UUID planetId = invite.getPlanetId();
                List<PlanetInvite> planetInvites = this.getFromCache(planetId);

                if (planetInvites == null) {
                    planetInvites = new ArrayList<>();
                    planetInvites.add(invite);
                    this.add(planetId, planetInvites);
                } else if (!planetInvites.contains(invite)) {
                    planetInvites.add(invite);
                    this.addToCache(planetId, planetInvites);
                }
            }

            return invites;
        } catch (Exception e) {
            DEBUG_LOGGER.error(
                    DebugSourceImpl.PLANET_DATA,
                    "Failed to load invites by " + fieldName + " " + fieldValue + ": " + e.getMessage()
            );
            return new ArrayList<>();
        }
    }

    /**
     * Loads all planet invites where the specified player is the recipient.
     *
     * @param playerId The UUID of the player to load invites for
     * @return List of PlanetInvite objects for the specified player
     */
    // FIXME should be called ASYNC!!
    public @NotNull List<@NotNull PlanetInvite> loadInvitesForRecipient(@NotNull UUID playerId) {
        this.unLoadInvitesForRecipient(playerId);
        return this.loadInvitesByField("recipientId", playerId);
    }

    /**
     * Unloads all planet invites for a specific recipient by removing them from the cache.
     * Invites for planets which are still loaded will not be uncached because the planet might still use them
     * When the planet is shutdown it will uncache all its invites with it.
     *
     * @param playerId The UUID of the recipient whose invites should be unloaded
     */
    public void unLoadInvitesForRecipient(@NotNull UUID playerId) {
        final PlanetManager planetManager = INSTANCE.getPlanetManager();
        this.getMap().entrySet().stream()
                // don't uncache invites for planets that are still loaded
                .filter(entry -> !planetManager.has(entry.getKey()))
                .filter(entry -> entry.getValue().removeIf(invite -> invite.getRecipientId().equals(playerId)))
                .forEach(entry -> {
                    if (entry.getValue().isEmpty())
                        this.removeFromCache(entry.getKey());
                });
    }

    /**
     * Loads all planet invites where the specified player is the sender.
     *
     * @param senderId The UUID of the player who sent the invites
     * @return List of PlanetInvite objects sent by the specified player
     */
    // FIXME should be called ASYNC!!
    // FIXME is never called. Should it be??? seems to work fine without this lol
    public @NotNull List<@NotNull PlanetInvite> loadInvitesForSender(@NotNull UUID senderId) {
        this.unLoadInvitesForSender(senderId);
        return this.loadInvitesByField("senderId", senderId);
    }

    /**
     * Unloads all planet invites for a specific sender by removing them from the cache.
     * Invites for planets which are still loaded will not be uncached because the planet might still use them
     * When the planet is shutdown it will uncache all it's invites with it.
     *
     * @param senderId The UUID of the sender whose invites should be unloaded
     */
    public void unLoadInvitesForSender(@NotNull UUID senderId) {
        final PlanetManager planetManager = INSTANCE.getPlanetManager();
        this.getMap().entrySet().stream()
                // don't uncache invites for planets that are still loaded
                .filter(entry -> !planetManager.has(entry.getKey()))
                .filter(entry -> entry.getValue().removeIf(invite -> invite.getSenderId().equals(senderId)))
                .forEach(entry -> {
                    if (entry.getValue().isEmpty())
                        this.removeFromCache(entry.getKey());
                });
    }

    /**
     * Retrieves all invites for a specific recipient from the cached map.
     *
     * @param playerId The UUID of the recipient
     * @return List of PlanetInvite objects for the specified recipient
     */
    public @NotNull List<@NotNull PlanetInvite> getInvitesForRecipient(@NotNull UUID playerId) {
        return this.getMap().entrySet().stream()
                .flatMap(entry -> entry.getValue().stream()
                        .filter(invite -> invite.getRecipientId().equals(playerId)))
                .toList();
    }

    /**
     * Retrieves all invites sent by a specific sender from the cached map.
     *
     * @param senderId The UUID of the sender
     * @return List of PlanetInvite objects sent by the specified sender
     */
    public @NotNull List<@NotNull PlanetInvite> getInvitesForSender(@NotNull UUID senderId) {
        return this.getMap().entrySet().stream()
                .flatMap(entry -> entry.getValue().stream()
                        .filter(invite -> invite.getSenderId().equals(senderId)))
                .toList();
    }
}