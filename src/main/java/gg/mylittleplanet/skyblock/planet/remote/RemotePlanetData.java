package gg.mylittleplanet.skyblock.planet.remote;

import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.skyblock.boosters.Booster;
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

import java.util.*;
import java.util.stream.Collectors;

/**
 * Represents a limited view of {@link PlanetData}, primarily used for sending data about the planet
 * to other servers or clients without sending the entire planet data.
 */
@Getter
@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
@Unmodifiable
public final class RemotePlanetData {
    private final @NotNull String templateName;
    private final @NotNull UUID planetId;
    private final boolean publicHome;
    private final @NotNull Map<@NotNull UUID, @NotNull RemotePlanetMember> members;
    private final @NotNull Set<@NotNull UUID> invitedMembers;
    private final long planetBankBalance;
    private final long planetBankLimit;
    private final int planetMemberLimit;
    private final @NotNull Set<@NotNull Booster> boosters;

    public static @NotNull RemotePlanetData of(@NotNull PlanetInstance planetInstance) {
        return of(planetInstance.getPlanetData());
    }

    public static @NotNull RemotePlanetData of(@NotNull PlanetData planetData) {
        final PlanetInvitesManager invitesManager = MLPSkyblock.INSTANCE.getPlanetInvitesManager();
        final UUID planetId = planetData.getPlanetId();

        return new RemotePlanetData(
                planetData.getTemplateName(),
                planetId,
                Boolean.TRUE.equals(planetData.getSetting(PlanetSettingImpl.PUBLIC_HOME).getValue()),
                planetData.getMembers().entrySet().stream()
                        .collect(Collectors.toUnmodifiableMap(
                                Map.Entry::getKey,
                                entry -> new RemotePlanetMember(
                                        entry.getValue().getSettings().keySet().stream()
                                                .map(Enum::name)
                                                .collect(Collectors.toUnmodifiableSet())
                                )
                        ))
                ,
                invitesManager.getOrDefault(planetId, ArrayList::new).stream()
                        .map(PlanetInvite::getRecipientId)
                        .collect(Collectors.toUnmodifiableSet()),
                planetData.getPlanetBankBalance(),
                planetData.getPlanetBankLimit(),
                planetData.getMemberLimit(),
                planetData.getBoosters()
        );
    }

    @Unmodifiable
    public @NotNull Set<@NotNull UUID> getMemberUUIDs(boolean includeOwner) {
        if (includeOwner) {
            final Set<UUID> allMembers = new HashSet<>(members.keySet());
            allMembers.add(planetId); // Include the owner
            return Set.copyOf(allMembers);
        }
        return Set.copyOf(members.keySet());
    }
}
