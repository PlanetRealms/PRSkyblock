package gg.mylittleplanet.skyblock.planet.invite;

import gg.mylittleplanet.morphia.annotations.*;
import gg.mylittleplanet.skyblock.planet.config.PlanetGlobalConfig;
import lombok.*;
import org.bson.types.ObjectId;
import org.jetbrains.annotations.NotNull;

import java.util.Date;
import java.util.UUID;

/**
 * Represents an invitation to become a member of a planet.
 * This class is used to store information about invites sent to players.
 * Documents are automatically deleted by MongoDB when expiresAt is reached.
 */
@Entity(value = "planets.invites", useDiscriminator = false)
@NoArgsConstructor(access = AccessLevel.PUBLIC) // No-args constructor for Morphia
@Getter
@ToString
@EqualsAndHashCode(of = "objectId")
public final class PlanetInvite {
    @Id
    private ObjectId objectId;

    // TTL index with variable expiration - MongoDB deletes when current time >= expiresAt
    @Indexed(options = @IndexOptions(expireAfterSeconds = 1))
    private Date expiresAt;

    @Indexed
    private UUID planetId;
    @Indexed
    private UUID senderId;
    @Indexed
    private UUID recipientId;

    /**
     * Creates a new invite with the default expiration time.
     */
    public PlanetInvite(@NotNull UUID planetId, @NotNull UUID senderId, @NotNull UUID recipientId) {
        this.objectId = new ObjectId();
        this.planetId = planetId;
        this.senderId = senderId;
        this.recipientId = recipientId;
        this.expiresAt = new Date(System.currentTimeMillis() + (PlanetGlobalConfig.PlanetInvite.EXPIRE_TIME.get() * 1000L));
    }

    /**
     * Checks if the invite is expired based on the current time.
     *
     * @return true if the invite is expired, false otherwise
     */
    public boolean isExpired() {
        return expiresAt == null || System.currentTimeMillis() > expiresAt.getTime();
    }
}