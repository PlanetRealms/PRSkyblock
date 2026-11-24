package com.planetrealms.skyblock.planet.remote;

import com.planetrealms.protocol.planet.ProtocolPlanetData;
import com.planetrealms.protocol.booster.ProtocolBooster;
import com.planetrealms.skyblock.planet.PlanetInstance;
import com.planetrealms.skyblock.planet.config.PlanetConfig;
import com.planetrealms.skyblock.planet.data.PlanetData;
import com.planetrealms.skyblock.planet.points.PlanetPoints;
import com.planetrealms.skyblock.planet.region.RegionChallengeState;
import com.planetrealms.skyblock.planet.season.SeasonalPlanetData;
import com.planetrealms.skyblock.planet.settings.PlanetSettingsView;
import com.planetrealms.skyblock.planet.settings.RemotePlanetSettings;
import com.planetrealms.skyblock.planet.upgrade.PlanetUpgrade;
import com.planetrealms.skyblock.planet.upgrade.PlanetUpgradeView;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.bukkit.entity.Entity;
import org.jetbrains.annotations.NotNullByDefault;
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
@NotNullByDefault
public final class RemotePlanetData implements PlanetUpgradeView {
    private final String templateName;
    private final UUID planetId;
    private final Map<UUID, RemotePlanetMember> members;
    private final long bankBalance;
    @Unmodifiable
    private final Map<PlanetUpgrade, Integer> upgrades;
    private final Set<String> unlockedRegions;
    private final int regionUnlockPoints;
    private final Set<String> rewardedRegions;
    private final Map<String, RegionChallengeState> regionChallenges;
    private final PlanetPoints points;
    private final Set<ProtocolBooster> boosters;
    private final Map<Integer, SeasonalPlanetData> seasonalData;
    private final int purchasedPointsToday;
    private final long purchasePointTimestamp;
    @Getter(AccessLevel.NONE)
    private final RemotePlanetSettings settings;
    private final long lastMemberActivityTimestamp;
    private final Set<UUID> playersInWorld;
    private final Set<UUID> bannedVisitors;
    private final Map<String, Long> activityStats;

    public PlanetSettingsView getSettings() {
        return settings;
    }

    public ProtocolPlanetData toProtocolData() {
        return new ProtocolPlanetData(
                planetId,
                this.getMembersUUIDs(false)
        );
    }

    @Override
    public PlanetConfig getPlanetConfig() {
        return INSTANCE.getPlanetConfigManager().getOrThrow(templateName);
    }

    public static RemotePlanetData of(PlanetInstance planetInstance) {
        return of(planetInstance.getPlanetData());
    }

    public static RemotePlanetData of(PlanetData planetData) {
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
                planetData.getRegionUnlockPoints(),
                Set.copyOf(planetData.getRewardedRegions()),
                Map.copyOf(planetData.getRegionChallenges()),
                planetData.getPoints(),
                planetData.getBoosters(),
                Map.copyOf(planetData.getSeasonalData()),
                planetData.getPurchasedPointsToday(),
                planetData.getPurchasePointTimestamp(),
                RemotePlanetSettings.of(planetData.getSettings()),
                planetData.getLastMemberActivityTimestamp(),
                planetData.getPlayersInWorld().stream()
                        .map(Entity::getUniqueId)
                        .collect(Collectors.toUnmodifiableSet()),
                planetData.getBannedVisitors(),
                planetData.getActivityStats() != null ? Map.copyOf(planetData.getActivityStats()) : Collections.emptyMap()
        );
    }

    public long getActivityStat(String key) {
        return this.activityStats.getOrDefault(key, 0L);
    }

    public boolean isMember(UUID playerId, boolean includeOwner) {
        return (includeOwner && this.planetId.equals(playerId)) || this.members.containsKey(playerId);
    }

    @Unmodifiable
    public Set<UUID> getMembersUUIDs(boolean includeOwner) {
        if (includeOwner) {
            final Set<UUID> allMembers = new HashSet<>(members.keySet());
            allMembers.add(planetId); // Include the owner
            return Set.copyOf(allMembers);
        }
        return Set.copyOf(members.keySet());
    }

    public boolean isVisitor(UUID playerId) {
        return this.playersInWorld.contains(playerId) && !this.isMember(playerId, true);
    }

    public boolean hasVisitors() {
        for (UUID playerId : this.playersInWorld)
            if (!this.isMember(playerId, true)) return true;
        return false;
    }

    public int getVisitorCount() {
        int count = 0;
        for (UUID playerId : this.playersInWorld)
            if (!this.isMember(playerId, true)) count++;
        return count;
    }

    /**
     * Retrieves the UUIDs of all visitors (non-members) currently in the planet's world.
     *
     * @return an unmodifiable set of visitor UUIDs
     */
    public Set<UUID> getVisitorsUUIDs() {
        return playersInWorld.stream()
                .filter(uuid -> !this.isMember(uuid, true))
                .collect(Collectors.toUnmodifiableSet());
    }
    
    @Override
    public int getUpgradeLevel(final PlanetUpgrade upgrade) {
        return this.upgrades.getOrDefault(upgrade, upgrade.getStartingLevel());
    }
}
