package com.planetrealms.skyblock.planet.data;

import com.google.common.collect.Sets;
import com.planetrealms.commons.utils.TimeUtils;
import com.planetrealms.morphia.annotations.Entity;
import com.planetrealms.morphia.annotations.Id;
import com.planetrealms.morphia.annotations.PostLoad;
import com.planetrealms.morphia.annotations.Transient;
import com.planetrealms.protocol.location.LocationData;
import com.planetrealms.protocol.logging.DebugSourceImpl;
import com.planetrealms.skyblock.PRSkyblock;
import com.planetrealms.protocol.booster.ProtocolBooster;
import com.planetrealms.skyblock.planet.PlanetInstance;
import com.planetrealms.skyblock.planet.bin.BinnedItem;
import com.planetrealms.skyblock.planet.bin.PlanetBinConfig;
import com.planetrealms.skyblock.planet.border.PlanetBorder;
import com.planetrealms.skyblock.planet.config.PlanetConfig;
import com.planetrealms.skyblock.planet.config.PlanetConfigManager;
import com.planetrealms.skyblock.planet.crops.PlanetCrop;
import com.planetrealms.skyblock.planet.data.event.PlanetDataUpdateEvent;
import com.planetrealms.skyblock.planet.member.PlanetMember;
import com.planetrealms.skyblock.planet.points.PlanetPoints;
import com.planetrealms.skyblock.planet.points.source.PlanetPointsContext;
import com.planetrealms.skyblock.planet.points.source.PlanetPointsSourceType;
import com.planetrealms.skyblock.planet.remote.RemotePlanetData;
import com.planetrealms.skyblock.planet.region.PlanetRegionConfig;
import com.planetrealms.skyblock.planet.region.PlanetRegionProgress;
import com.planetrealms.skyblock.planet.region.RegionChallengeState;
import com.planetrealms.skyblock.planet.region.PlanetRegionUnlockRequirements;
import com.planetrealms.skyblock.requirement.planet.RemotePlanetRequirementContext;
import com.planetrealms.skyblock.planet.remote.communication.PlanetDataUpdateNotification;
import com.planetrealms.skyblock.planet.season.SeasonalPlanetData;
import com.planetrealms.skyblock.planet.settings.PlanetSettings;
import com.planetrealms.skyblock.planet.spawner.PlanetSpawner;
import com.planetrealms.skyblock.planet.upgrade.PlanetUpgrade;
import com.planetrealms.skyblock.planet.upgrade.PlanetUpgrades;
import com.planetrealms.skyblock.planet.upgrade.PlanetUpgradeView;
import com.planetrealms.skyblock.player.PRPlayerManager;
import com.planetrealms.protocol.communication.BackendCommunicator;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.*;

import java.util.*;
import java.util.stream.Collectors;

import static com.planetrealms.skyblock.PRSkyblock.DEBUG_LOGGER;
import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

/**
 * Represents the core modifiable data for a planet system.
 * This class stores persistent planet state in the database, including members, resources, upgrades,
 * and settings. It serves as the primary data holder.
 *
 * <p><strong>Remote Synchronization:</strong> {@link RemotePlanetData} copies mutable collections when a
 * stable snapshot is needed. Changes to remote fields call {@link #postRemoteChange()} to broadcast updates
 * via {@link PlanetDataUpdateNotification} across servers.</p>
 *
 * <p><strong>Local Modifications:</strong> Fields not part of remote data (e.g., ore generators)
 * can be accessed directly using Lombok setters, as they are local to the server hosting the planet instance.</p>
 *
 * <p><strong>Thread Safety:</strong> Some collections might use locks to ensure thread-safe access. Always read
 * the implementation details of each method.</p>
 *
 * @see RemotePlanetData
 * @see PlanetInstance
 */
@SuppressWarnings("FieldMayBeFinal")
@Entity(value = "planets", useDiscriminator = false)
@NoArgsConstructor(access = AccessLevel.PUBLIC)
@NotNullByDefault
public class PlanetData implements PlanetUpgradeView {
    private static final int MAX_BINNED_ITEMS = 45;

    // the server currently locking this planet for editing, null if not locked
    @Getter
    @Setter
    private @Nullable String lockedBy;
    // the same UUID as the owner's player UUID
    @Id
    @Getter
    @UnknownNullability
    private UUID planetId;
    @Getter
    @UnknownNullability
    private String templateName;
    private HashMap<UUID, LocationData> savedPlayerLocations = new HashMap<>();
    private HashMap<UUID, PlanetMember> members = new HashMap<>();
    private ArrayList<BinnedItem> binnedItems = new ArrayList<>();
    private transient final Object binnedItemsLock = new Object();
    @Getter
    @UnknownNullability
    private LocationData planetHomeLocation;  // will be set later when the planet world is created
    @Getter
    private PlanetPoints points = new PlanetPoints();
    @Getter
    private PlanetSettings settings = new PlanetSettings(new HashMap<>());
    @Getter
    private long bankBalance;
    // no getter here! Should only be accessed through wrapper methods to ensure modifications are tracked and remote updates are posted.
    private @UnknownNullability PlanetUpgrades upgrades;
    // Persistent region ownership. The computed border is never saved.
    @Unmodifiable
    @UnknownNullability
    private Set<String> unlockedRegions;
    @Getter
    private int regionUnlockPoints;
    private Set<String> rewardedRegions = new HashSet<>();
    private Map<String, RegionChallengeState> regionChallenges = new HashMap<>();
    private Map<String, Long> activityStats = new HashMap<>();

    private Set<ProtocolBooster> boosters = Sets.newConcurrentHashSet();
    private HashMap<Integer, SeasonalPlanetData> seasonalData = new HashMap<>();
    @Getter
    private int purchasedPointsToday;
    @Getter
    private long purchasePointTimestamp;
    private Set<LocationData> playerOwnedBlocks = Sets.newConcurrentHashSet();
    private Set<PlanetSpawner> spawners = Sets.newConcurrentHashSet();
    private Set<PlanetCrop> crops = Sets.newConcurrentHashSet();
    @Getter
    private @Nullable String planetTag;
    /*
     Timestamp of the last activity by any member (including owner) on the planet.
     Currently only updated if member joins/quits the planet.
     If we need more granularity, we can update it on other actions too.
    */
    @Getter
    private long lastMemberActivityTimestamp;
    private final @Transient Set<Player> playersInWorld = Sets.newConcurrentHashSet();
    private Set<UUID> bannedVisitors = Sets.newConcurrentHashSet();

    public PlanetData(UUID planetId, String templateName) {
        this.planetId = planetId;
        this.templateName = templateName;
        this.upgrades = new PlanetUpgrades(templateName);
        this.unlockedRegions = Set.of(this.getPlanetConfig().regionsConfig().getStartingRegion());
    }

    public void savePlayerLocation(UUID playerId, LocationData locationData) {
        DEBUG_LOGGER.debug(
                DebugSourceImpl.PLANET_DATA,
                String.format(
                        "Saving player %s location on planet %s, location: %s",
                        playerId,
                        this.planetId,
                        locationData
                )
        );
        this.savedPlayerLocations.put(playerId, locationData);
        // No need to postRemoteChange as this is not part of RemotePlanetData
    }

    /**
     * Removes the saved location of a player on this planet.
     * This method is package-private to restrict access to the PlanetDataManager.
     * It does not trigger a remote change notification, as saved player locations are not part of RemotePlanetData.
     *
     * @param playerId The UUID of the player whose saved location is to be removed.
     */
    void removeSavedPlayerLocation(UUID playerId) {
        DEBUG_LOGGER.debug(
                DebugSourceImpl.PLANET_DATA,
                String.format(
                        "Removing saved player %s location on planet %s",
                        playerId,
                        this.planetId
                )
        );
        this.savedPlayerLocations.remove(playerId);
        // No need to postRemoteChange as this is not part of RemotePlanetData
    }

    @UnmodifiableView
    public Map<UUID, LocationData> getSavedPlayerLocations() {
        return Collections.unmodifiableMap(savedPlayerLocations);
    }

    public void addMember(UUID memberId, PlanetMember planetMember) {
        this.members.put(memberId, planetMember);
        this.postRemoteChange();
    }

    /**
     * Removes a member from the planet's member list.
     * This method is package-private to restrict access to the PlanetDataManager.
     * It also triggers a remote change notification to update other servers about the member removal.
     */
    void removeMember(UUID memberId) {
        this.members.remove(memberId);
        this.postRemoteChange();
    }

    @UnmodifiableView
    public Map<UUID, PlanetMember> getMembers() {
        return Collections.unmodifiableMap(members);
    }

    /**
     * Checks whether a player is a planet member.
     *
     * @param includeOwner whether the planet owner is considered a member
     */
    public boolean isMember(UUID playerId, boolean includeOwner) {
        return (includeOwner && this.planetId.equals(playerId)) || this.members.containsKey(playerId);
    }

    @Unmodifiable
    public Set<UUID> getMembersUUIDs(boolean includeOwner) {
        if (!includeOwner) return
                Set.copyOf(members.keySet());
        final Set<UUID> allMembers = new HashSet<>(members.size() + 1);
        allMembers.addAll(members.keySet());
        allMembers.add(planetId);
        return Set.copyOf(allMembers);
    }

    @Unmodifiable
    public Set<Player> getOnlineMembers(boolean includeOwner) {
        final Set<Player> onlineMembers = new HashSet<>();
        for (UUID memberId : this.members.keySet()) {
            final Player onlinePlayer = Bukkit.getPlayer(memberId);
            if (onlinePlayer != null)
                onlineMembers.add(onlinePlayer);
        }
        if (includeOwner) {
            final Player owner = Bukkit.getPlayer(planetId);
            if (owner != null)
                onlineMembers.add(owner);
        }
        return Set.copyOf(onlineMembers);
    }

    @Unmodifiable
    public Set<UUID> getRemoteOnlineMembers(boolean includeOwner) {
        final PRPlayerManager playerManager = INSTANCE.getPlayerManager();

        final Set<UUID> onlineMembers = new HashSet<>();
        for (UUID memberId : this.members.keySet())
            if (playerManager.isOnline(memberId))
                onlineMembers.add(memberId);

        if (includeOwner && playerManager.isOnline(this.planetId))
            onlineMembers.add(this.planetId);

        return Set.copyOf(onlineMembers);
    }

    /**
     * Removes a specific binned item from the planet's bin.
     * This method is synchronized to ensure thread safety when accessing the binned items list.
     *
     * @param item The binned item to remove.
     * @return true if the item was successfully removed, false otherwise.
     * @implNote Should be run asynchronously to avoid blocking the main thread.
     */
    public boolean removeBinnedItem(BinnedItem item) {
        synchronized (binnedItemsLock) {
            return binnedItems.remove(item);
        }
    }

    /**
     * Removes a collection of binned items from the planet's bin.
     * This method is synchronized to ensure thread safety when accessing the binned items list.
     *
     * @param items The collection of binned items to remove.
     * @return true if any items were successfully removed, false otherwise.
     * @implNote Should be run asynchronously to avoid blocking the main thread.
     */
    public boolean removeBinnedItems(Collection<BinnedItem> items) {
        boolean removed;
        synchronized (binnedItemsLock) {
            removed = binnedItems.removeAll(items);
        }
        // postRemoteChange not needed as bin can also be accessed while on the planet
        return removed;
    }

    public boolean hasBinnedItems() {
        synchronized (binnedItemsLock) {
            return !this.binnedItems.isEmpty();
        }
    }

    /**
     * Retrieves an unmodifiable set of the current binned items.
     * This method is synchronized to ensure thread safety when accessing the binned items list.
     *
     * @return An unmodifiable set of binned items.
     * @implNote Should be run asynchronously to avoid blocking the main thread.
     */
    @Unmodifiable
    public Set<BinnedItem> getBinnedItems() {
        synchronized (binnedItemsLock) {
            return Set.copyOf(binnedItems);
        }
    }

    public void addPlayerToWorld(Player player) {
        if (this.playersInWorld.add(player))
            this.postRemoteChange();
    }

    public void removePlayerFromWorld(Player player) {
        if (this.playersInWorld.remove(player))
            this.postRemoteChange();
    }

    public boolean hasPlayersInWorld() {
        return !this.playersInWorld.isEmpty();
    }

    @UnmodifiableView
    public Set<Player> getPlayersInWorld() {
        return Collections.unmodifiableSet(this.playersInWorld);
    }

    public void banVisitor(UUID visitorId) {
        this.bannedVisitors.add(visitorId);
        this.postRemoteChange();
    }

    public void unBanVisitor(UUID visitorId) {
        this.bannedVisitors.remove(visitorId);
        this.postRemoteChange();
    }

    @UnmodifiableView
    public Set<UUID> getBannedVisitors() {
        return Collections.unmodifiableSet(this.bannedVisitors);
    }

    /**
     * Gets the set of visitors currently in the planet's world.
     * Visitors are defined as players who are in the world but are not members of the planet.
     *
     * @return An unmodifiable set of players who are visitors in the planet's world.
     */
    @Unmodifiable
    public Set<Player> getVisitors() {
        return this.getPlayersInWorld().stream()
                .filter(player -> !this.isMember(player.getUniqueId(), true))
                .collect(Collectors.toUnmodifiableSet());
    }

    public void setPlanetHomeLocation(LocationData planetHomeLocation) {
        this.planetHomeLocation = planetHomeLocation;
        this.postRemoteChange();
    }

    /**
     * Sets the planet tag for this planet.
     * This method is package-private to restrict access to the PlanetDataManager.
     * It also triggers a remote change notification to update other servers about the tag change.
     *
     * @param planetTag The new tag for the planet, or null to remove the tag.
     */
    void setPlanetTag(@Nullable String planetTag) {
        this.planetTag = planetTag;
        this.postRemoteChange();
    }


    public void addBooster(ProtocolBooster booster) {
        this.boosters.add(booster);
        this.postRemoteChange();
    }

    public void removeBooster(UUID boosterId) {
        final boolean result = this.boosters.removeIf(booster -> booster.getUuid().equals(boosterId));
        if (result)
            this.postRemoteChange();
    }

    @UnmodifiableView
    public Set<ProtocolBooster> getBoosters() {
        return Collections.unmodifiableSet(boosters);
    }

    public void addSeasonalData(int seasonNumber, SeasonalPlanetData data) {
        this.seasonalData.put(seasonNumber, data);
        this.postRemoteChange();
    }

    @UnmodifiableView
    public Map<Integer, SeasonalPlanetData> getSeasonalData() {
        return Collections.unmodifiableMap(this.seasonalData);
    }

    public <T extends PlanetPointsContext> void addPoints(PlanetPointsSourceType source, T context) {
        points.addPoints(this, source, context);
        this.postRemoteChange();
    }

    public void setAmplifiedPoints(float points) {
        this.points.setAmplifiedPointsEarnedToday(points);
        this.postRemoteChange();
    }

    public float getRemainingDailyAmplifiedPoints() {
        return INSTANCE.getGlobalSeasonManager().getSeasonInfo().maxAmplifiedPointsPerDay() - this.points.getAmplifiedPointsEarnedToday();
    }

    public PlanetConfig getPlanetConfig() {
        final PlanetConfigManager planetConfigManager = INSTANCE.getPlanetConfigManager();

        return planetConfigManager.getOrThrow(
                templateName,
                () -> new IllegalStateException("Planet config not found for template world: " + templateName)
        );
    }

    /**
     * Adds items to the binned items list with an expiration time based on the planet's bin configuration.
     *
     * @param itemStacks The item stacks to add to the bin.
     * @implNote Should be run asynchronously to avoid blocking the main thread.
     * @see #addItemsToBin(BinnedItem...)
     */
    public void addItemsToBin(ItemStack... itemStacks) {
        final PlanetConfig planetConfig = this.getPlanetConfig();
        final PlanetBinConfig planetBinConfig = planetConfig.binConfig();

        this.addItemsToBin(Arrays.stream(itemStacks)
                .map(itemStack -> new BinnedItem(
                        itemStack,
                        System.currentTimeMillis() + planetBinConfig.getItemExpiryMillis()
                ))
                .toArray(BinnedItem[]::new)
        );
    }

    /**
     * Adds items to the binned items list, ensuring that the total number of items does not exceed the maximum limit.
     * If adding the new items would exceed the limit, the oldest items are removed first.
     * This method is synchronized to ensure thread safety when accessing the binned items list.
     *
     * @param items The items to add to the bin.
     * @implNote Should be run asynchronously to avoid blocking the main thread.
     */
    public void addItemsToBin(BinnedItem... items) {
        this.filterBinnedItems();

        synchronized (binnedItemsLock) {
            int totalNeeded = binnedItems.size() + items.length;
            if (totalNeeded > MAX_BINNED_ITEMS) {
                // Sort by expiration timestamp in ascending order (oldest first)
                binnedItems.sort(Comparator.comparingLong(BinnedItem::expiration));

                int itemsToRemove = totalNeeded - MAX_BINNED_ITEMS;
                binnedItems.subList(0, itemsToRemove).clear();
            }

            Collections.addAll(binnedItems, items);
        }

        // postRemoteChange not needed as bin can also be accessed while on the planet
    }

    /**
     * Removes expired items from the binned items list.
     * This method is synchronized to ensure thread safety when accessing the binned items list.
     *
     * @implNote Should be run asynchronously to avoid blocking the main thread.
     */
    public void filterBinnedItems() {
        synchronized (binnedItemsLock) {
            binnedItems.removeIf(BinnedItem::isExpired);
        }
    }

    public boolean withdrawFromBank(long amount) {
        if (amount <= 0 || bankBalance < amount) return false;

        this.setBankBalance(this.getBankBalance() - amount);
        this.postRemoteChange();
        return true;
    }

    public boolean depositToBank(long amount) {
        if (amount <= 0) return false;

        this.setBankBalance(this.getBankBalance() + amount);
        this.postRemoteChange();
        return true;
    }

    public void setBankBalance(long amount) {
        this.bankBalance = amount;
        this.postRemoteChange();
    }

    @PostLoad
    void postPlanetLoad() {
        if (System.currentTimeMillis() >= this.getPurchasePointTimestamp())
            this.purchasedPointsToday = 0;

        if (this.templateName != null) {
            this.upgrades.setTemplateName(this.templateName);
            this.unlockedRegions = Set.copyOf(this.unlockedRegions);
        }
    }

    /*
     * Done this way to avoid exposing the internal upgrades map directly, which could lead to unintended modifications.
     */
    public boolean upgrade(PlanetUpgrade upgrade) {
        final boolean upgraded = this.upgrades.upgrade(upgrade);
        if (upgraded)
            this.postRemoteChange();
        return upgraded;
    }

    @Unmodifiable
    public Map<PlanetUpgrade, Integer> getUpgradesMap() {
        if (this.upgrades == null) return Collections.emptyMap();
        return this.upgrades.getUpgradesMap();
    }

    @Override
    public int getUpgradeLevel(final PlanetUpgrade upgrade) {
        return this.upgrades.getUpgradeLevel(upgrade);
    }

    /**
     * Returns an immutable snapshot of the planet's unlocked regions.
     */
    @Override
    @Unmodifiable
    public Set<String> getUnlockedRegions() {
        return this.unlockedRegions;
    }

    @Override
    public PlanetBorder getPlanetBorder() {
        return this.getPlanetConfig().regionsConfig().border(this.unlockedRegions);
    }

    @UnmodifiableView
    public Set<String> getRewardedRegions() {
        return Collections.unmodifiableSet(this.rewardedRegions);
    }

    @UnmodifiableView
    public Map<String, RegionChallengeState> getRegionChallenges() {
        return Collections.unmodifiableMap(this.regionChallenges);
    }

    public long getActivityStat(String key) {
        return this.activityStats != null ? this.activityStats.getOrDefault(key, 0L) : 0L;
    }

    public void setActivityStat(String key, long value) {
        if (this.activityStats == null) this.activityStats = new HashMap<>();
        this.activityStats.put(key, value);
        this.postRemoteChange();
    }

    public void addActivityStat(String key, long amount) {
        if (amount <= 0) return;
        if (this.activityStats == null) this.activityStats = new HashMap<>();
        this.activityStats.merge(key, amount, Long::sum);
        this.postRemoteChange();
    }

    @UnmodifiableView
    public Map<String, Long> getActivityStats() {
        return this.activityStats != null ? Collections.unmodifiableMap(this.activityStats) : Collections.emptyMap();
    }

    /**
     * Refresh progression in three phases: sample cumulative baselines, complete
     * calendar challenges, then award region points. Snapshot data is rebuilt
     * between phases, not after every individual map write.
     *
     * Call on the primary thread; region unlocks use the same thread.
     */
    public void refreshRegionProgress() {
        final var config = this.getPlanetConfig().regionsConfig();
        final List<PlanetRegionConfig> pending = new ArrayList<>();
        for (final String regionId : this.unlockedRegions) {
            if (this.rewardedRegions.contains(regionId)) continue;
            final PlanetRegionConfig region = config.getRegions().get(regionId);
            if (region != null) pending.add(region);
        }
        if (pending.isEmpty()) return;

        RemotePlanetData snapshot = RemotePlanetData.of(this);
        RemotePlanetRequirementContext context = new RemotePlanetRequirementContext(snapshot);

        final boolean baselinesChanged = this.observeChallengeBaselines(pending, context);
        if (baselinesChanged) {
            snapshot = RemotePlanetData.of(this);
            context = new RemotePlanetRequirementContext(snapshot);
        }

        final boolean completionsChanged = this.completeCalendarChallenges(pending, snapshot, context);
        if (completionsChanged) snapshot = RemotePlanetData.of(this);

        boolean rewardsChanged = false;
        for (final PlanetRegionConfig region : pending) {
            if (!PlanetRegionProgress.isComplete(region, snapshot)) continue;

            this.rewardedRegions.add(region.id());
            this.regionUnlockPoints++;
            rewardsChanged = true;
            // A later region may use unlock points as a requirement.
            snapshot = RemotePlanetData.of(this);
        }

        if (baselinesChanged || completionsChanged || rewardsChanged)
            this.postRemoteChange();
    }

    /**
     * Observe lifetime stats before evaluating requirements. A new UTC window
     * starts from the last observed value, preserving the first action after
     * rollover even if its stat update was already applied.
     */
    private boolean observeChallengeBaselines(
            List<PlanetRegionConfig> regions, RemotePlanetRequirementContext context
    ) {
        boolean changed = false;
        for (final PlanetRegionConfig region : regions) {
            for (final var entry : PlanetRegionProgress.entries(region)) {
                if (!PlanetRegionProgress.isIncremental(entry)) continue;

                final String key = PlanetRegionProgress.challengeKey(region.id(), entry);
                final long period = PlanetRegionProgress.currentPeriod(entry.period());
                final double current = PlanetRegionProgress.currentValue(entry, context);
                final RegionChallengeState previous = this.regionChallenges.getOrDefault(
                        key, new RegionChallengeState()
                );
                final RegionChallengeState observed = previous.observe(period, current);
                if (observed == previous) continue;

                this.regionChallenges.put(key, observed);
                if (previous.getBaselinePeriod() != observed.getBaselinePeriod())
                    changed = true;
            }
        }
        return changed;
    }

    /** Save once-per-period completion flags without rebuilding the snapshot on each write. */
    private boolean completeCalendarChallenges(
            List<PlanetRegionConfig> regions,
            RemotePlanetData snapshot,
            RemotePlanetRequirementContext context
    ) {
        boolean changed = false;
        for (final PlanetRegionConfig region : regions) {
            for (final var entry : PlanetRegionProgress.entries(region)) {
                if (entry.period() == PlanetRegionProgress.Period.ONCE) continue;

                final String key = PlanetRegionProgress.challengeKey(region.id(), entry);
                final long period = PlanetRegionProgress.currentPeriod(entry.period());
                final RegionChallengeState previous = this.regionChallenges.getOrDefault(
                        key, new RegionChallengeState()
                );
                if (previous.isCompletedIn(period)) continue;
                if (!PlanetRegionProgress.isMet(region.id(), entry, snapshot, context)) continue;

                this.regionChallenges.put(key, previous.complete(period));
                changed = true;
            }
        }
        return changed;
    }

    /**
     * Check all configured unlock requirements and commit ownership plus any
     * resource charges together. Admin force bypasses both checks and charges.
     */
    public boolean unlockRegion(String id, boolean force) {
        final var regions = this.getPlanetConfig().regionsConfig();
        final PlanetRegionConfig region = regions.getRegions().get(id);
        if (region == null || this.unlockedRegions.contains(id)) return false;

        if (!force) {
            if (!regions.canUnlock(this.unlockedRegions, id)
                    || !PlanetRegionUnlockRequirements.areMet(region, RemotePlanetData.of(this)))
                return false;
            final var costs = PlanetRegionUnlockRequirements.costs(region);
            this.regionUnlockPoints -= costs.points();
            this.bankBalance -= costs.bank();
        }

        final Set<String> updated = new HashSet<>(this.unlockedRegions);
        updated.add(id);
        this.unlockedRegions = Set.copyOf(updated);
        this.postRemoteChange();
        return true;
    }

    /**
     * Revoke a region and any inaccessible descendants. This persists only
     * unlocked regions, so admins or players can unlock them again later.
     */
    public boolean lockRegion(String id) {
        final var regions = this.getPlanetConfig().regionsConfig();
        if (!regions.canLock(this.unlockedRegions, id))
            return false;

        this.unlockedRegions = regions.regionsRemainingAfterLock(this.unlockedRegions, id);
        this.postRemoteChange();
        return true;
    }

    public void purchasePoint(int points) {
        this.purchasePointTimestamp = TimeUtils.getNextDayStartTimestamp();
        this.purchasedPointsToday += points;

        this.points.addBonusPoints(points);
        this.postRemoteChange();
    }

    public void setPurchasedPointsToday(int purchasedPointsToday) {
        this.purchasedPointsToday = purchasedPointsToday;
        this.postRemoteChange();
    }

    public void addPlayerOwnedBlock(LocationData locationData) {
        this.playerOwnedBlocks.add(locationData);
        // postRemote not needed because it's not in RemotePlanetData
    }

    public void removePlayerOwnedBlock(LocationData locationData) {
        this.playerOwnedBlocks.remove(locationData);
        // postRemote not needed because it's not in RemotePlanetData
    }

    @UnmodifiableView
    public Set<LocationData> getPlayerOwnedBlocks() {
        return Collections.unmodifiableSet(playerOwnedBlocks);
    }

    public void addSpawner(PlanetSpawner spawner) {
        this.spawners.add(spawner);
        // postRemote not needed because it's not in RemotePlanetData
    }

    public void removeSpawner(PlanetSpawner spawner) {
        this.spawners.remove(spawner);
        // postRemote not needed because it's not in RemotePlanetData
    }

    public boolean hasSpawner(PlanetSpawner spawner) {
        return this.spawners.contains(spawner);
    }

    @UnmodifiableView
    public Set<PlanetSpawner> getSpawners() {
        return Collections.unmodifiableSet(spawners);
    }

    public void addCrop(PlanetCrop crop) {
        this.crops.add(crop);
        // postRemote not needed because it's not in RemotePlanetData
    }

    public void removeCrop(PlanetCrop crop) {
        this.crops.remove(crop);
        // postRemote not needed because it's not in RemotePlanetData
    }

    public boolean hasCrop(PlanetCrop crop) {
        return this.crops.contains(crop);
    }

    @UnmodifiableView
    public Set<PlanetCrop> getCrops() {
        return Collections.unmodifiableSet(crops);
    }

    public void setLastMemberActivityTimestamp(long lastMemberActivityTimestamp) {
        this.lastMemberActivityTimestamp = lastMemberActivityTimestamp;
        this.postRemoteChange();
    }

    public void postRemoteChange() {
        // Check if the data is valid - this can be null if it's used as part of a projection
        if (this.templateName == null || PRSkyblock.INSTANCE == null || PRSkyblock.INSTANCE.getCommunicator() == null) return;

        // Notify the remote event bus about the update
        final BackendCommunicator communicator = PRSkyblock.INSTANCE.getCommunicator();
        communicator.broadcast(new PlanetDataUpdateNotification(RemotePlanetData.of(this)));

        new PlanetDataUpdateEvent(this).callEvent();
    }

    public void setNewSeason(int currentSeason) {
        this.addSeasonalData(currentSeason, new SeasonalPlanetData(points));
        this.points = new PlanetPoints();
        // postRemoteChange either not needed or will be called by the season change task
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (!(obj instanceof PlanetData that)) return false;
        return planetId.equals(that.planetId);
    }
}