package com.planetrealms.skyblock.planet.remote;

import com.planetrealms.skyblock.planet.member.PlanetMember;
import com.planetrealms.skyblock.planet.member.RemotePlanetMemberSettings;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Unmodifiable;

/**
 * Represents a limited view of {@link PlanetMember}, primarily used for sending data about the planet
 * members to other servers or clients without sending the entire member data.
 */
@Unmodifiable
public record RemotePlanetMember(
        long joinedPlanetTimestamp,
        @NotNull RemotePlanetMemberSettings settings
) {

    public static @NotNull RemotePlanetMember of(@NotNull PlanetMember member) {
        return new RemotePlanetMember(
                member.getJoinedPlanetTimestamp(),
                RemotePlanetMemberSettings.of(member.getSettings())
        );
    }
}
