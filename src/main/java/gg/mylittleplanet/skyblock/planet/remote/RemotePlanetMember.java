package gg.mylittleplanet.skyblock.planet.remote;

import gg.mylittleplanet.skyblock.planet.member.PlanetMember;
import gg.mylittleplanet.skyblock.planet.member.PlanetMemberSettings;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Unmodifiable;

/**
 * Represents a limited view of {@link PlanetMember}, primarily used for sending data about the planet
 * members to other servers or clients without sending the entire member data.
 */
@Unmodifiable
public record RemotePlanetMember(
        long joinedPlanetTimestamp,
        @NotNull PlanetMemberSettings settings
) {

    public static @NotNull RemotePlanetMember of(@NotNull PlanetMember member) {
        return new RemotePlanetMember(
                member.getJoinedPlanetTimestamp(),
                member.getSettings()
        );
    }
}
