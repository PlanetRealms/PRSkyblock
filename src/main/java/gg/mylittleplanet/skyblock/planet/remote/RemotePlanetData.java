package gg.mylittleplanet.skyblock.planet.remote;

import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.skyblock.planet.PlanetInstance;
import gg.mylittleplanet.skyblock.planet.data.PlanetData;
import gg.mylittleplanet.skyblock.planet.invite.PlanetInvite;
import gg.mylittleplanet.skyblock.planet.invite.PlanetInvitesManager;
import gg.mylittleplanet.skyblock.planet.settings.PlanetSettingImpl;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Unmodifiable;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Represents a limited view of {@link PlanetData}, primarily used for sending data about the planet
 * to other servers or clients without sending the entire planet data.
 */
@Getter
@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
public final class RemotePlanetData {
    private final @NotNull UUID planetId;
    private final boolean publicHome;
    private final @NotNull Set<@NotNull UUID> members;
    private final @NotNull Set<@NotNull UUID> invitedMembers;

    public static @NotNull RemotePlanetData of(@NotNull PlanetInstance planetInstance) {
        return of(planetInstance.getPlanetData());
    }

    public static @NotNull RemotePlanetData of(@NotNull PlanetData planetData) {
        final PlanetInvitesManager invitesManager = MLPSkyblock.INSTANCE.getPlanetInvitesManager();
        return new RemotePlanetData(
                planetData.getPlanetId(),
                Boolean.TRUE.equals(planetData.getSetting(PlanetSettingImpl.PUBLIC_HOME).getValue()),
                planetData.getMembersUUIDs(true),
                invitesManager.get(planetData.getPlanetId()).stream()
                        .map(PlanetInvite::getRecipientId)
                        .collect(Collectors.toUnmodifiableSet())
        );
    }

    @Unmodifiable
    public @NotNull Set<@NotNull UUID> getMembers(boolean includeOwner) {
        if (includeOwner) {
            Set<UUID> allMembers = new HashSet<>(members);
            allMembers.add(planetId); // Include the owner
            return Set.copyOf(allMembers);
        }
        return Set.copyOf(members);
    }
}
