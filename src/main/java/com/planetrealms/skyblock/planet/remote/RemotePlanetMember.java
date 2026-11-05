package com.planetrealms.skyblock.planet.remote;

import com.planetrealms.skyblock.planet.member.PlanetMember;
import org.jetbrains.annotations.NotNull;

/** Deeply immutable member data sent to other servers. */
public record RemotePlanetMember(long joinedPlanetTimestamp, @NotNull RemotePlanetMemberSettings settings) {
    public static @NotNull RemotePlanetMember of(@NotNull PlanetMember member) {
        return new RemotePlanetMember(
                member.getJoinedPlanetTimestamp(),
                RemotePlanetMemberSettings.of(member.getSettings())
        );
    }
}
