package gg.mylittleplanet.skyblock.planet.remote;

import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.skyblock.booster.Booster;
import gg.mylittleplanet.skyblock.planet.PlanetInstance;
import gg.mylittleplanet.skyblock.planet.config.PlanetConfig;
import gg.mylittleplanet.skyblock.planet.data.PlanetData;
import gg.mylittleplanet.skyblock.planet.invite.PlanetInvite;
import gg.mylittleplanet.skyblock.planet.invite.PlanetInvitesManager;
import gg.mylittleplanet.skyblock.planet.points.PlanetPoints;
import gg.mylittleplanet.skyblock.planet.season.SeasonalPlanetData;
import gg.mylittleplanet.skyblock.planet.settings.PlanetSettingImpl;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Unmodifiable;

import java.util.*;
import java.util.stream.Collectors;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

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
    private final long bankBalance;
    private final long bankLimit;
    private final int memberLimit;
    private final int sizeUpgrade;
    private final int bankLimitUpgrade;
    private final int memberLimitUpgrade;
    private final int cropsGrowthSpeedUpgrade;
    private final @NotNull PlanetPoints points;
    private final @NotNull Set<@NotNull Booster> boosters;
    private final @NotNull HashMap<@NotNull Integer, @NotNull SeasonalPlanetData> seasonalData;
    private final int purchasedPointsToday;

    public @NotNull PlanetConfig getPlanetConfig() {
        return INSTANCE.getPlanetConfigManager().getOrThrow(templateName);
    }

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
                        )),
                invitesManager.getOrDefault(planetId, ArrayList::new).stream()
                        .map(PlanetInvite::getRecipientId)
                        .collect(Collectors.toUnmodifiableSet()),
                planetData.getBankBalance(),
                planetData.getBankLimit(),
                planetData.getMemberLimit(),
                planetData.getSizeUpgrade(),
                planetData.getBankLimitUpgrade(),
                planetData.getMemberLimitUpgrade(),
                planetData.getCropsGrowthSpeedUpgrade(),
                planetData.getPoints(),
                planetData.getBoosters(),
                planetData.getSeasonalData(),
                planetData.getPurchasedPointsToday()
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
