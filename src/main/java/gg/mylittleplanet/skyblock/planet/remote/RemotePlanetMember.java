package gg.mylittleplanet.skyblock.planet.remote;

import gg.mylittleplanet.skyblock.planet.member.PlanetMember;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.jetbrains.annotations.NotNull;

import java.util.Set;

/**
 * Represents a limited view of {@link PlanetMember}, primarily used for sending data about the planet
 * members to other servers or clients without sending the entire member data.
 */
@Getter
@RequiredArgsConstructor
public class RemotePlanetMember {
    // enum names of PlanetMemberSettingImpl and PlanetSettingImpl
    private final @NotNull Set<@NotNull String> permissions;
}
