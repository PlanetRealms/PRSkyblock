package com.planetrealms.skyblock.planet.remote;

import com.planetrealms.protocol.planet.ProtocolPlanetData;
import com.planetrealms.skyblock.booster.Booster;
import com.planetrealms.skyblock.planet.PlanetInstance;
import com.planetrealms.skyblock.planet.config.PlanetConfig;
import com.planetrealms.skyblock.planet.data.PlanetData;
import com.planetrealms.skyblock.planet.points.PlanetPoints;
import com.planetrealms.skyblock.planet.season.SeasonalPlanetData;
import com.planetrealms.skyblock.planet.settings.PlanetSettings;
import com.planetrealms.skyblock.planet.upgrade.PlanetUpgrade;
import com.planetrealms.skyblock.planet.upgrade.PlanetUpgradeView;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.bukkit.entity.Entity;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Unmodifiable;

import java.util.*;
import java.util.stream.Collectors;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

/**
 * Represents a limited view of {@link PlanetData}, primarily used for sending data about the planet
 * to other servers or clients without sending the entire planet data.
 */
@Getter
@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
@Unmodifiable
public final class RemotePlanetData implements PlanetUpgradeView {
    private final @NotNull String templateName;
    private final @NotNull UUID planetId;
    private final @NotNull Map<@NotNull UUID, @NotNull RemotePlanetMember> members;
    private final long bankBalance;
    @Unmodifiable
    private final @NotNull Map<@NotNull PlanetUpgrade, @NotNull Integer> upgrades;
    private final @NotNull Set<@NotNull String> unlockedRegions;
    private final @NotNull PlanetPoints points;
    private final @NotNull Set<@NotNull Booster> boosters;
    private final @NotNull Map<@NotNull Integer, @NotNull SeasonalPlanetData> seasonalData;
    private final int purchasedPointsToday;
    private final long purchasePointTimestamp;
    private final @NotNull PlanetSettings settings;
    private final long lastMemberActivityTimestamp;
    private final @NotNull Set<@NotNull UUID> playersInWorld;
    private final @NotNull Set<@NotNull UUID> bannedVisitors;

    public @NotNull ProtocolPlanetData toProtocolData() {
        return new ProtocolPlanetData(
                planetId,
                this.getMembersUUIDs(false)
        );
    }

    @Override
    public @NotNull PlanetConfig getPlanetConfig() {
        return INSTANCE.getPlanetConfigManager().getOrThrow(templateName);
    }

    public static @NotNull RemotePlanetData of(@NotNull PlanetInstance planetInstance) {
        return of(planetInstance.getPlanetData());
    }

    public static @NotNull RemotePlanetData of(@NotNull PlanetData planetData) {
        final UUID planetId = planetData.getPlanetId();

        return new RemotePlanetData(
                planetData.getTemplateName(),
                planetId,
                planetData.getMembers().entrySet().stream()
                        .collect(Collectors.toUnmodifiableMap(
                                Map.Entry::getKey,
                                entry -> RemotePlanetMember.of(entry.getValue())
                        )),
                planetData.getBankBalance(),
                Map.copyOf(planetData.getUpgradesMap()),
                planetData.getUnlockedRegions(),
                planetData.getPoints(),
                planetData.getBoosters(),
                planetData.getSeasonalData(),
                planetData.getPurchasedPointsToday(),
                planetData.getPurchasePointTimestamp(),
                planetData.getSettings(),
                planetData.getLastMemberActivityTimestamp(),
                planetData.getPlayersInWorld().stream()
                        .map(Entity::getUniqueId)
                        .collect(Collectors.toUnmodifiableSet()),
                planetData.getBannedVisitors()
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

    /**
     * Retrieves the UUIDs of all visitors (non-members) currently in the planet's world.
     *
     * @return an unmodifiable set of visitor UUIDs
     */
    public @NotNull Set<@NotNull UUID> getVisitorsUUIDs() {
        final Set<UUID> memberUUIDs = this.getMembersUUIDs(true);
        return playersInWorld.stream()
                .filter(uuid -> !memberUUIDs.contains(uuid))
                .collect(Collectors.toUnmodifiableSet());
    }
    
    @Override
    public int getUpgradeLevel(@NotNull final PlanetUpgrade upgrade) {
        return upgrade == PlanetUpgrade.LEVEL && this.getPlanetConfig().regions() != null
                ? this.unlockedRegions.size()
                : upgrades.getOrDefault(upgrade, upgrade.getStartingLevel());
    }
}
