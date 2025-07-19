package gg.mylittleplanet.skyblock.planet.invite;

import dev.morphia.Datastore;
import dev.morphia.query.MorphiaCursor;
import dev.morphia.query.filters.Filters;
import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.skyblock.database.MongoDataMapListManager;
import gg.mylittleplanet.toolkit.task.Tasks;
import org.jetbrains.annotations.NotNull;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

/**
 * MongoDB-backed manager for PlanetInvites entities using Morphia.
 */
public class PlanetInvitesManager extends MongoDataMapListManager<UUID, PlanetInvite> {

    public PlanetInvitesManager(
            @NotNull MLPSkyblock plugin,
            @NotNull Datastore datastore
    ) {
        super(
                new ConcurrentHashMap<>(),
                plugin,
                datastore,
                PlanetInvite.class,
                "planetId",
                uuid -> uuid // UUID is already the Morphia @Id
        );

        this.runExpireTask();
    }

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
                expiredInvites.forEach((key, value) ->
                        value.forEach(planetInvite ->
                                this.removeFromList(key, planetInvite)
                        )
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
        // FIXME I think scheduling is not needed
    }


    public boolean removeFromList(@NotNull UUID key, @NotNull UUID recipientId) {
        final List<PlanetInvite> values = super.get(key);
        if (values == null)
            return false;

        final boolean result = values.removeIf(invite -> invite.getRecipientId().equals(recipientId));
        if (result) {
            this.modifiedKeys.add(key);
            if (values.isEmpty()) {
                super.remove(key);
                deletedKeys.add(key);
            }
        }
        return result;
    }

    /**
     * Loads all planet invites where the specified player is the recipient.
     * This filters invites from the database based on the recipient ID field.
     *
     * @param playerId The UUID of the player to load invites for
     * @return List of PlanetInvite objects for the specified player
     */
    public @NotNull List<@NotNull PlanetInvite> loadInvitesForPlayer(@NotNull UUID playerId) {
        final List<PlanetInvite> invites = new ArrayList<>();

        try (MorphiaCursor<PlanetInvite> cursor = datastore.find(entityClass)
                .filter(Filters.eq("recipientId", playerId))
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
            plugin.getLogger().severe("Failed to load invites for player " + playerId + ": " + e.getMessage());
            return new ArrayList<>();
        }
    }

    public void unCacheInvitesForPlayer(@NotNull UUID playerId) {
        this.getMap().entrySet().stream()
                .filter(entry -> entry.getValue().removeIf(invite -> invite.getRecipientId().equals(playerId)))
                .forEach(entry -> {
                    if (entry.getValue().isEmpty())
                        this.removeFromCache(entry.getKey());
                });
    }

    /**
     * Retrieves all invites for a specific player, either from the cache or by loading from the database.
     *
     * @param playerId The UUID of the player to get invites for
     * @return List of UUIDs representing the planet IDs for which the player has invites
     */
    public @NotNull List<@NotNull UUID> getInvitesForPlayer(@NotNull UUID playerId) {
        final List<PlanetInvite> cachedInvites = this.getFromCache(playerId);
        if (cachedInvites != null) {
            // Return cached invites
            return cachedInvites.stream()
                    .map(PlanetInvite::getPlanetId)
                    .toList();
        } else {
            // Load invites from the database
            final List<PlanetInvite> loadedInvites = this.loadInvitesForPlayer(playerId);
            return loadedInvites.stream()
                    .map(PlanetInvite::getPlanetId)
                    .toList();
        }
    }
}