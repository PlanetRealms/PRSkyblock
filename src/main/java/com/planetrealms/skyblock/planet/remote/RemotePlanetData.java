package com.planetrealms.skyblock.planet.remote;

import com.planetrealms.protocol.planet.ProtocolPlanetData;
import com.planetrealms.skyblock.planet.PlanetInstance;
import com.planetrealms.skyblock.planet.config.PlanetConfig;
import com.planetrealms.skyblock.planet.data.PlanetData;
import com.planetrealms.skyblock.planet.remote.points.RemotePlanetPoints;
import com.planetrealms.skyblock.planet.upgrade.PlanetUpgrade;
import com.planetrealms.skyblock.planet.upgrade.PlanetUpgradeView;
import org.bukkit.entity.Entity;
import org.jetbrains.annotations.NotNullByDefault;

import java.util.*;
import java.util.stream.Collectors;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

/**
 * Deeply immutable, detached cross-server snapshot. Every mutable source object is
 * converted to an immutable value; Gson's record constructor also copies collections.
 * Updating PlanetData must create and broadcast a new snapshot.
 */
@NotNullByDefault
public record RemotePlanetData(
        String templateName,
        UUID planetId,
        Map<UUID, RemotePlanetMember> members,
        long bankBalance,
        Map<PlanetUpgrade, Integer> upgrades,
        Set<String> unlockedRegions,
        RemotePlanetPoints points,
        Set<RemoteBooster> boosters,
        Map<Integer, RemoteSeasonalPlanetData> seasonalData,
        int purchasedPointsToday,
        long purchasePointTimestamp,
        RemotePlanetSettings settings,
        long lastMemberActivityTimestamp,
        Set<UUID> playersInWorld,
        Set<UUID> bannedVisitors
) implements PlanetUpgradeView {
    public RemotePlanetData {
        members = Map.copyOf(members);
        upgrades = Map.copyOf(upgrades);
        unlockedRegions = Set.copyOf(unlockedRegions);
        boosters = Set.copyOf(boosters);
        seasonalData = Map.copyOf(seasonalData);
        playersInWorld = Set.copyOf(playersInWorld);
        bannedVisitors = Set.copyOf(bannedVisitors);
    }

    /**
     * Preserve the class's former identity semantics. RemotePlanetManager keeps
     * snapshots in HashSet instances, so deep record hashCode/equals would hash
     * the entire planet history and statistics on every cache replacement.
     */
    @Override
    public boolean equals(Object other) {
        return this == other;
    }

    @Override
    public int hashCode() {
        return System.identityHashCode(this);
    }

    public ProtocolPlanetData toProtocolData() {
        return new ProtocolPlanetData(planetId, getMembersUUIDs(false));
    }

    @Override
    public PlanetConfig getPlanetConfig() {
        return INSTANCE.getPlanetConfigManager().getOrThrow(templateName);
    }

    public static RemotePlanetData of(PlanetInstance planetInstance) {
        return of(planetInstance.getPlanetData());
    }

    public static RemotePlanetData of(PlanetData data) {
        return new RemotePlanetData(
                data.getTemplateName(),
                data.getPlanetId(),
                data.getMembers().entrySet().stream().collect(Collectors.toUnmodifiableMap(
                        Map.Entry::getKey,
                        entry -> RemotePlanetMember.of(entry.getValue())
                )),
                data.getBankBalance(),
                Map.copyOf(data.getUpgradesMap()),
                data.getUnlockedRegions(),
                RemotePlanetPoints.of(data.getPoints()),
                data.getBoosters().stream().map(RemoteBooster::of).collect(Collectors.toUnmodifiableSet()),
                data.getSeasonalData().entrySet().stream().collect(Collectors.toUnmodifiableMap(
                        Map.Entry::getKey,
                        entry -> RemoteSeasonalPlanetData.of(entry.getValue())
                )),
                data.getPurchasedPointsToday(),
                data.getPurchasePointTimestamp(),
                RemotePlanetSettings.of(data.getSettings()),
                data.getLastMemberActivityTimestamp(),
                data.getPlayersInWorld().stream().map(Entity::getUniqueId).collect(Collectors.toUnmodifiableSet()),
                data.getBannedVisitors()
        );
    }

    public String getTemplateName() { return templateName; }
    public UUID getPlanetId() { return planetId; }
    public Map<UUID, RemotePlanetMember> getMembers() { return members; }
    public long getBankBalance() { return bankBalance; }
    public Map<PlanetUpgrade, Integer> getUpgrades() { return upgrades; }
    @Override public Set<String> getUnlockedRegions() { return unlockedRegions; }
    public RemotePlanetPoints getPoints() { return points; }
    public Set<RemoteBooster> getBoosters() { return boosters; }
    public Map<Integer, RemoteSeasonalPlanetData> getSeasonalData() { return seasonalData; }
    public int getPurchasedPointsToday() { return purchasedPointsToday; }
    public long getPurchasePointTimestamp() { return purchasePointTimestamp; }
    public RemotePlanetSettings getSettings() { return settings; }
    public long getLastMemberActivityTimestamp() { return lastMemberActivityTimestamp; }
    public Set<UUID> getPlayersInWorld() { return playersInWorld; }
    public Set<UUID> getBannedVisitors() { return bannedVisitors; }

    public boolean isMember(UUID id, boolean includeOwner) {
        return (includeOwner && planetId.equals(id)) || members.containsKey(id);
    }

    public Set<UUID> getMembersUUIDs(boolean includeOwner) {
        if (!includeOwner) return Set.copyOf(members.keySet());
        final Set<UUID> all = new HashSet<>(members.keySet());
        all.add(planetId);
        return Set.copyOf(all);
    }

    public boolean isVisitor(UUID id) {
        return playersInWorld.contains(id) && !isMember(id, true);
    }

    public boolean hasVisitors() {
        return playersInWorld.stream().anyMatch(id -> !isMember(id, true));
    }

    public int getVisitorCount() {
        return (int) playersInWorld.stream().filter(id -> !isMember(id, true)).count();
    }

    public Set<UUID> getVisitorsUUIDs() {
        return playersInWorld.stream().filter(id -> !isMember(id, true))
                .collect(Collectors.toUnmodifiableSet());
    }

    @Override
    public int getUpgradeLevel(PlanetUpgrade upgrade) {
        return upgrades.getOrDefault(upgrade, upgrade.getStartingLevel());
    }
}
