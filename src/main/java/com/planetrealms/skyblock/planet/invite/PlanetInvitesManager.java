package com.planetrealms.skyblock.planet.invite;

import com.planetrealms.commons.mongo.MongoDataManager;
import com.planetrealms.morphia.Datastore;
import com.planetrealms.morphia.DeleteOptions;
import com.planetrealms.morphia.query.filters.Filters;
import com.planetrealms.protocol.logging.DebugSourceImpl;
import org.bukkit.Bukkit;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Unmodifiable;

import java.util.*;
import java.util.function.Predicate;
import java.util.logging.Level;
import java.util.stream.Collectors;

import static com.planetrealms.skyblock.PRSkyblock.DEBUG_LOGGER;

/**
 * MongoDB-backed manager for PlanetInvites entities using Morphia.
 * Stores invites in a map where the key is the planet ID and the value is a list of PlanetInvite objects.
 */
public class PlanetInvitesManager extends MongoDataManager<PlanetInvite> {
    protected final Set<PlanetInvite> onlyCachedValues = new HashSet<>();

    public PlanetInvitesManager(@NotNull Datastore datastore) {
        super(
                datastore,
                PlanetInvite.class
        );
    }

    @Override
    public void scheduleSaving(@NotNull Runnable saveAction) {
        // all saves are done manually
    }

    public boolean hasInvited(@NotNull UUID senderId, @NotNull UUID recipientId) {
        return this.getInvitesForSender(senderId).stream()
                .anyMatch(invite -> invite.getRecipientId().equals(recipientId));
    }

    @Unmodifiable
    public @NotNull Set<@NotNull PlanetInvite> getInvitesForPlanet(@NotNull UUID planetId) {
        return this.getInvitesFiltered(invite -> invite.getPlanetId().equals(planetId));
    }

    @Unmodifiable
    public @NotNull Set<@NotNull PlanetInvite> getInvitesForRecipient(@NotNull UUID recipientId) {
        return this.getInvitesFiltered(invite -> invite.getRecipientId().equals(recipientId));
    }

    @Unmodifiable
    public @NotNull Set<@NotNull PlanetInvite> getInvitesForSender(@NotNull UUID senderId) {
        return this.getInvitesFiltered(invite -> invite.getSenderId().equals(senderId));
    }

    @Unmodifiable
    private @NotNull Set<@NotNull PlanetInvite> getInvitesFiltered(@NotNull Predicate<@NotNull PlanetInvite> filter) {
        return Set.copyOf(this.getSet()).stream()
                .filter(filter)
                .filter(invite -> {
                    if (invite.isExpired()) {
                        this.remove(invite);
                        return false;
                    }
                    return true;
                })
                .collect(Collectors.toUnmodifiableSet());
    }

    @Unmodifiable
    public @NotNull Set<@NotNull PlanetInvite> loadInvitesForPlanetSync(@NotNull UUID planetId) {
        return this.loadInvitesForSync(planetId, "planetId");
    }

    @Unmodifiable
    public @NotNull Set<@NotNull PlanetInvite> loadInvitesForRecipientSync(@NotNull UUID recipientId) {
        return this.loadInvitesForSync(recipientId, "recipientId");
    }

    @Unmodifiable
    public @NotNull Set<@NotNull PlanetInvite> loadInvitesForSenderSync(@NotNull UUID senderId) {
        return this.loadInvitesForSync(senderId, "senderId");
    }

    @Unmodifiable
    private @NotNull Set<@NotNull PlanetInvite> loadInvitesForSync(@NotNull UUID fieldId, @NotNull String fieldName) {
        if (Bukkit.isPrimaryThread())
            DEBUG_LOGGER.error(
                    DebugSourceImpl.PLANET_INVITE,
                    "WARNING: loadInvitesFor() method should not be called on the main thread! This can cause server lag. Field: " + fieldName + ", ID: " + fieldId
            );

        final var query = datastore.find(PlanetInvite.class)
                .filter(Filters.eq(fieldName, fieldId));
        try (var cursor = query.iterator()) {
            final var invites = cursor.toList();
            this.addAll(invites);
            return Set.copyOf(invites);
        }
    }

    /**
     * Loads all invites involving the specified player (as sender or recipient) from MongoDB and adds them to the cache.
     *
     * @param playerId The UUID of the player to load invites for
     * @return A set of PlanetInvite objects involving the specified player
     */
    public @NotNull Set<@NotNull PlanetInvite> loadInvitesInvolvingSync(@NotNull UUID playerId) {
        if (Bukkit.isPrimaryThread())
            DEBUG_LOGGER.error(
                    DebugSourceImpl.PLANET_INVITE,
                    "WARNING: loadInvitesInvolving() method should not be called on the main thread! This can cause server lag. Player ID: " + playerId
            );

        final var query = datastore.find(PlanetInvite.class)
                .filter(Filters.or(
                        Filters.eq("senderId", playerId),
                        Filters.eq("recipientId", playerId)
                ));
        try (var cursor = query.iterator()) {
            final var invites = cursor.toList();
            this.addAll(invites);
            return Set.copyOf(invites);
        }
    }

    @Override
    public boolean addToCache(@NotNull PlanetInvite data) {
        if (super.addToCache(data)) {
            this.onlyCachedValues.add(data);
            return true;
        }
        return false;
    }

    @Override
    public boolean saveAction() {
        this.getSet().removeIf(PlanetInvite::isExpired);
        try {
            for (PlanetInvite value : this.removedValues)
                this.datastore.delete(value);

            for (PlanetInvite value : this.addedValues)
                this.datastore.save(value);

            this.removedValues.clear();
            this.addedValues.clear();
            return true;
        } catch (Exception e) {
            this.logger.log(Level.SEVERE, "Failed to save data to MongoDB for " + this.entityClass.getSimpleName(), e);
            return false;
        }
    }

    public int removeInvitesInvolvingSync(@NotNull UUID playerId) {
        if (Bukkit.isPrimaryThread())
            DEBUG_LOGGER.error(
                    DebugSourceImpl.PLANET_INVITE,
                    "WARNING: removeInvitesInvolving() method should not be called on the main thread! This can cause server lag. Player ID: " + playerId
            );

        final var query = datastore.find(PlanetInvite.class)
                .filter(Filters.or(
                        Filters.eq("senderId", playerId),
                        Filters.eq("recipientId", playerId),
                        Filters.eq("planetId", playerId) // His own planet invites should also be removed
                ));
        try (var cursor = query.iterator()) {
            final var invitesToRemove = cursor.toList();

            if (invitesToRemove.isEmpty())
                return 0;

            // Remove from MongoDB
            datastore.delete(invitesToRemove, new DeleteOptions().multi(true));

            // Remove from cache
            invitesToRemove.forEach(this::remove);

            this.saveAction();

            return invitesToRemove.size();
        }
    }
}