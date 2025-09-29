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
import gg.mylittleplanet.skyblock.planet.settings.PlanetSettings;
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
    private final @NotNull Map<@NotNull UUID, @NotNull RemotePlanetMember> members;
    private final @NotNull Set<@NotNull UUID> invitedMembers;
    private final long bankBalance;
    private final long bankLimit;
    private final int memberLimit;
    private final int sizeUpgrade;
    private final int bankLimitUpgrade;
    private final int memberLimitUpgrade;
    private final int cropsGrowthSpeedUpgrade;
    private final int generatorCooldownReductionUpgrade;
    private final int spawnerTimerReductionUpgrade;
    private final @NotNull PlanetPoints points;
    private final @NotNull Set<@NotNull Booster> boosters;
    private final @NotNull Map<@NotNull Integer, @NotNull SeasonalPlanetData> seasonalData;
    private final int purchasedPointsToday;
    private final long purchasePointTimestamp;
    private final @NotNull PlanetSettings settings;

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
                planetData.getMembers().entrySet().stream()
                        .collect(Collectors.toUnmodifiableMap(
                                Map.Entry::getKey,
                                entry -> RemotePlanetMember.of(entry.getValue())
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
                planetData.getGeneratorCooldownReductionUpgrade(),
                planetData.getSpawnerTimeReductionUpgrade(),
                planetData.getPoints(),
                Set.copyOf(planetData.getBoosters()),
                Map.copyOf(planetData.getSeasonalData()),
                planetData.getPurchasedPointsToday(),
                planetData.getPurchasePointTimestamp(),
                planetData.getSettings()
        );
    }

    @Unmodifiable
    public @NotNull Set<@NotNull UUID> getMembersUUIDs(boolean includeOwner) {
        if (includeOwner) {
            final Set<UUID> allMembers = new HashSet<>(members.keySet());
            allMembers.add(planetId); // Include the owner
            return Set.copyOf(allMembers);
        }
        return Set.copyOf(members.keySet());
    }
}
