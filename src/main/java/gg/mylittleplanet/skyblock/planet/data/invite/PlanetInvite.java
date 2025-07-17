package gg.mylittleplanet.skyblock.planet.data.invite;

import org.jetbrains.annotations.NotNull;

import java.util.UUID;

/**
 * Represents an invitation to become a member of a planet
 * This class is used to store information about invites sent to players.
 */
public record PlanetInvite(long timestamp, long expiryTimestamp, @NotNull UUID planetId) {

    /**
     * Checks if the invite is expired based on the current time.
     *
     * @return true if the invite is expired, false otherwise
     */
    public boolean isExpired() {
        return System.currentTimeMillis() > expiryTimestamp;
    }
}
