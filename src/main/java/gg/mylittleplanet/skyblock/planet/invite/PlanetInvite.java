package gg.mylittleplanet.skyblock.planet.invite;

import gg.mylittleplanet.morphia.annotations.Entity;
import gg.mylittleplanet.morphia.annotations.Id;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.bson.types.ObjectId;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

/**
 * Represents an invitation to become a member of a planet
 * This class is used to store information about invites sent to players.
 */
@Entity(value = "planets.invites", useDiscriminator = false)
@NoArgsConstructor(access = AccessLevel.PRIVATE) // No-args constructor for Morphia
@AllArgsConstructor
@Getter
public final class PlanetInvite {
    @Id
    private @NotNull ObjectId objectId;
    private long timestamp;
    private long expiryTimestamp;
    private @NotNull UUID planetId;
    private @NotNull UUID senderId;
    private @NotNull UUID recipientId;

    /**
     * Checks if the invite is expired based on the current time.
     *
     * @return true if the invite is expired, false otherwise
     */
    public boolean isExpired() {
        return System.currentTimeMillis() > expiryTimestamp;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (!(obj instanceof PlanetInvite that)) return false;
        return planetId.equals(that.planetId);
    }
}
