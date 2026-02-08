package gg.mylittleplanet.skyblock.planet.invite;

import gg.mylittleplanet.commons.mongo.MongoDataManager;
import gg.mylittleplanet.morphia.Datastore;
import gg.mylittleplanet.morphia.DeleteOptions;
import gg.mylittleplanet.morphia.query.filters.Filters;
import gg.mylittleplanet.protocol.DebugSourceImpl;
import org.bukkit.Bukkit;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Unmodifiable;

import java.util.*;

import static gg.mylittleplanet.skyblock.MLPSkyblock.DEBUG_LOGGER;

/**
 * MongoDB-backed manager for PlanetInvites entities using Morphia.
 * Stores invites in a map where the key is the planet ID and the value is a list of PlanetInvite objects.
 */
// FIXME reset invites sent when player changes his member planet id
public class PlanetInvitesManager extends MongoDataManager<PlanetInvite> {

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
    public @NotNull List<@NotNull PlanetInvite> getInvitesForPlanet(@NotNull UUID planetId) {
        // FIXME change to work only with cache and not load from database every time
        // FIXME also filter out expired invites
        return this.loadInvitesForPlanet(planetId);
    }

    @Unmodifiable
    public @NotNull List<@NotNull PlanetInvite> getInvitesForRecipient(@NotNull UUID recipientId) {
        // FIXME change to work only with cache and not load from database every time
        // FIXME also filter out expired invites
        return this.loadInvitesForRecipient(recipientId);
    }

    @Unmodifiable
    public @NotNull List<@NotNull PlanetInvite> getInvitesForSender(@NotNull UUID senderId) {
        // FIXME change to work only with cache and not load from database every time
        // FIXME also filter out expired invites
        return this.loadInvitesForSender(senderId);
    }

    @Unmodifiable
    public @NotNull List<@NotNull PlanetInvite> loadInvitesForPlanet(@NotNull UUID planetId) {
        return this.loadInvitesFor(planetId, "planetId");
    }

    @Unmodifiable
    public @NotNull List<@NotNull PlanetInvite> loadInvitesForRecipient(@NotNull UUID recipientId) {
        return this.loadInvitesFor(recipientId, "recipientId");
    }

    @Unmodifiable
    public @NotNull List<@NotNull PlanetInvite> loadInvitesForSender(@NotNull UUID senderId) {
        return this.loadInvitesFor(senderId, "senderId");
    }

    @Unmodifiable
    private @NotNull List<@NotNull PlanetInvite> loadInvitesFor(@NotNull UUID fieldId, @NotNull String fieldName) {
        if (Bukkit.isPrimaryThread())
            DEBUG_LOGGER.warn(
                    DebugSourceImpl.PLANET_INVITE,
                    "WARNING: loadInvitesFor() method should not be called on the main thread! This can cause server lag. Field: " + fieldName + ", ID: " + fieldId
            );

        final var query = datastore.find(PlanetInvite.class)
                .filter(Filters.eq(fieldName, fieldId));
        try (var cursor = query.iterator()) {
            final var invites = cursor.toList();
            this.addAll(invites);
            return List.copyOf(invites);
        }
    }

    public int removeInvitesInvolving(@NotNull UUID playerId) {
        if (Bukkit.isPrimaryThread())
            DEBUG_LOGGER.warn(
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