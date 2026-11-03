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
import com.planetrealms.skyblock.booster.Booster;
import com.planetrealms.skyblock.planet.PlanetInstance;
import com.planetrealms.skyblock.planet.bin.BinnedItem;
import com.planetrealms.skyblock.planet.bin.PlanetBinConfig;
import com.planetrealms.skyblock.planet.border.PlanetBorder;
import com.planetrealms.skyblock.planet.config.PlanetConfig;
import com.planetrealms.skyblock.planet.config.PlanetConfigManager;
import com.planetrealms.skyblock.planet.crops.PlanetCrop;
import com.planetrealms.skyblock.planet.data.event.PlanetDataUpdateEvent;
import com.planetrealms.skyblock.planet.member.PlanetMember;
import com.planetrealms.skyblock.planet.generator.PlanetOreGenerator;
import com.planetrealms.skyblock.planet.points.PlanetPoints;
import com.planetrealms.skyblock.planet.points.source.PlanetPointsContext;
import com.planetrealms.skyblock.planet.points.source.PlanetPointsSourceType;
import com.planetrealms.skyblock.planet.remote.RemotePlanetData;
import com.planetrealms.skyblock.planet.region.PlanetRegionProgress;
import com.planetrealms.skyblock.requirement.planet.RemotePlanetRequirementContext;
import com.planetrealms.skyblock.planet.remote.event.RemotePlanetDataUpdateEvent;
import com.planetrealms.skyblock.planet.remote.event.generator.RemotePlanetGeneratorSlotModifyEvent;
import com.planetrealms.skyblock.planet.season.SeasonalPlanetData;
import com.planetrealms.skyblock.planet.settings.PlanetSettings;
import com.planetrealms.skyblock.planet.spawner.PlanetSpawner;
import com.planetrealms.skyblock.planet.upgrade.PlanetUpgrade;
import com.planetrealms.skyblock.planet.upgrade.PlanetUpgrades;
import com.planetrealms.skyblock.planet.upgrade.PlanetUpgradeView;
import com.planetrealms.skyblock.player.PRPlayerManager;
import com.planetrealms.skyblock.player.pet.egg.PetEgg;
import com.planetrealms.toolkit.message_queue.RemoteEventBus;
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
 * <p><strong>Remote Synchronization:</strong> Fields exposed via {@link RemotePlanetData} need to be immutable
 * in getters (returning unmodifiable copies via {@code Map.copyOf()} or {@code Set.copyOf()}) to prevent
 * external modifications. Setter methods (manual, no Lombok) trigger {@link #postRemoteChange()} to broadcast
 * updates via {@link RemotePlanetDataUpdateEvent} across servers.</p>
 *
 * <p><strong>Local Modifications:</strong> Fields not part of remote data (e.g., pet eggs, ore generators)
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
    private Map<String, Long> regionChallengeCompletions = new HashMap<>();
    private Map<String, Double> regionChallengeBaselines = new HashMap<>();
    private Map<String, Long> regionChallengeBaselinePeriods = new HashMap<>();
    // Last observed cumulative stat, used to credit the first action after a UTC rollover.
    private Map<String, Double> regionChallengeLastValues = new HashMap<>();
    private Set<Booster> boosters = Sets.newConcurrentHashSet();
    private HashMap<Integer, SeasonalPlanetData> seasonalData = new HashMap<>();
    private Set<PetEgg> petEggs = Sets.newConcurrentHashSet();
    private Set<PlanetOreGenerator> oreGenerators = Sets.newConcurrentHashSet();
    @Getter
    private int oreGeneratorSlots;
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
        this.oreGeneratorSlots = this.getPlanetConfig().defaultOreGeneratorSlots();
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
        this.playersInWorld.add(player);
        this.postRemoteChange();
    }

    public void removePlayerFromWorld(Player player) {
        this.playersInWorld.remove(player);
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


    public void addBooster(Booster booster) {
        this.boosters.add(booster);
        this.postRemoteChange();
    }

    public void removeBooster(UUID boosterId) {
        final boolean result = this.boosters.removeIf(booster -> booster.getUuid().equals(boosterId));
        if (result)
            this.postRemoteChange();
    }

    @UnmodifiableView
    public Set<Booster> getBoosters() {
        return Collections.unmodifiableSet(boosters);
    }

    public void addSeasonalData(int seasonNumber, SeasonalPlanetData data) {
        this.seasonalData.put(seasonNumber, data);
        this.postRemoteChange();
    }

    @Unmodifiable
    public Map<Integer, SeasonalPlanetData> getSeasonalData() {
        return Map.copyOf(seasonalData);
    }

    public void addPetEgg(PetEgg petEgg) {
        this.petEggs.add(petEgg);
        // postRemote not needed because it's not in RemotePlanetData
    }

    public void removePetEgg(PetEgg petEgg) {
        this.petEggs.remove(petEgg);
        // postRemote not needed because it's not in RemotePlanetData
    }

    public boolean hasPetEgg(PetEgg petEgg) {
        return this.petEggs.contains(petEgg);
    }

    @UnmodifiableView
    public Set<PetEgg> getPetEggs() {
        return Collections.unmodifiableSet(petEggs);
    }

    public void addOreGenerator(PlanetOreGenerator oreGenerator) {
        this.oreGenerators.add(oreGenerator);
        // postRemote not needed because it's not in RemotePlanetData
    }

    public void removeOreGenerator(PlanetOreGenerator oreGenerator) {
        this.oreGenerators.remove(oreGenerator);
        // postRemote not needed because it's not in RemotePlanetData
    }

    public int getOreGeneratorCount() {
        return this.oreGenerators.size();
    }

    public boolean hasOreGenerator(PlanetOreGenerator generator) {
        return this.oreGenerators.contains(generator);
    }

    @UnmodifiableView
    public Set<PlanetOreGenerator> getOreGenerators() {
        return Collections.unmodifiableSet(oreGenerators);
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

    public void modifySlots(RemotePlanetGeneratorSlotModifyEvent.ModifyOperation operation, int slots) {
        switch (operation) {
            case ADD -> this.oreGeneratorSlots += slots;
            case SET -> this.oreGeneratorSlots = slots;
            case REMOVE -> this.oreGeneratorSlots -= Math.min(slots, this.oreGeneratorSlots);
        }
    }

    @PostLoad
    void postPlanetLoad() {
        if (this.rewardedRegions == null) this.rewardedRegions = new HashSet<>();
        if (this.regionChallengeCompletions == null) this.regionChallengeCompletions = new HashMap<>();
        if (this.regionChallengeBaselines == null) this.regionChallengeBaselines = new HashMap<>();
        if (this.regionChallengeBaselinePeriods == null) this.regionChallengeBaselinePeriods = new HashMap<>();
        if (this.regionChallengeLastValues == null) this.regionChallengeLastValues = new HashMap<>();
        if (System.currentTimeMillis() >= this.getPurchasePointTimestamp())
            this.purchasedPointsToday = 0;

        if (this.templateName != null)
            this.upgrades.setTemplateName(this.templateName);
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
        return this.upgrades.getUpgradesMap();
    }

    @Override
    public int getUpgradeLevel(final PlanetUpgrade upgrade) {
        return this.upgrades.getUpgradeLevel(upgrade);
    }

    /**
     * Return the actual persisted unlocked-region state.
     * <p>
     * PlanetUpgradeView's default implementation is only for config-only
     * views and always returns the starting region. Without this override,
     * callers such as region commands, GUI snapshots, remote synchronization
     * and locked-region markers all see stale starting-region-only data.
     * <p>
     * The field is replaced with an immutable snapshot on each mutation.
     * Defensive copying also protects against mutable collections restored
     * by persistence.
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

    @Unmodifiable
    public Set<String> getRewardedRegions() {
        return Set.copyOf(this.rewardedRegions);
    }

    @Unmodifiable
    public Map<String, Long> getRegionChallengeCompletions() {
        return Map.copyOf(this.regionChallengeCompletions);
    }

    @Unmodifiable
    public Map<String, Double> getRegionChallengeBaselines() {
        return Map.copyOf(this.regionChallengeBaselines);
    }

    @Unmodifiable
    public Map<String, Long> getRegionChallengeBaselinePeriods() {
        return Map.copyOf(this.regionChallengeBaselinePeriods);
    }

    /**
     * Store calendar challenge completions and award a single unlock point for
     * each completed owned region. Called on the primary thread after planet
     * data changes; broadcasting is deferred until the entire state is updated.
     */
    public void refreshRegionProgress() {
        boolean changed = false;
        final var config = this.getPlanetConfig().regionsConfig();

        RemotePlanetData snapshot = RemotePlanetData.of(this);
        RemotePlanetRequirementContext context = new RemotePlanetRequirementContext(snapshot);
        for (final String id : this.unlockedRegions) {
            if (this.rewardedRegions.contains(id)) continue;
            final var region = config.getRegions().get(id);
            if (region == null) continue;

            for (final var entry : PlanetRegionProgress.entries(region)) {
                if (entry.period() == PlanetRegionProgress.Period.ONCE) continue;

                final String key = PlanetRegionProgress.challengeKey(id, entry);
                final long period = PlanetRegionProgress.currentPeriod(entry.period());

                if (PlanetRegionProgress.isIncremental(entry)) {
                    final double current = PlanetRegionProgress.currentValue(entry, context);
                    final double previous = this.regionChallengeLastValues.getOrDefault(key, current);
                    if (this.regionChallengeBaselinePeriods.getOrDefault(key, Long.MIN_VALUE) != period) {
                        // The first stat update of a new day/week may already include
                        // progress. Start from the last observed value instead.
                        this.regionChallengeBaselines.put(key, previous);
                        this.regionChallengeBaselinePeriods.put(key, period);
                        changed = true;
                        snapshot = RemotePlanetData.of(this);
                        context = new RemotePlanetRequirementContext(snapshot);
                    }
                    this.regionChallengeLastValues.put(key, current);
                }

                if (!PlanetRegionProgress.isMet(id, entry, snapshot, context)
                        || Long.valueOf(period).equals(this.regionChallengeCompletions.get(key)))
                    continue;

                this.regionChallengeCompletions.put(key, period);
                changed = true;
                snapshot = RemotePlanetData.of(this);
                context = new RemotePlanetRequirementContext(snapshot);
            }

            if (PlanetRegionProgress.isComplete(region, snapshot)) {
                this.rewardedRegions.add(id);
                this.regionUnlockPoints++;
                changed = true;
                snapshot = RemotePlanetData.of(this);
                context = new RemotePlanetRequirementContext(snapshot);
            }
        }

        if (changed) this.postRemoteChange();
    }

    /**
     * Spend one earned region unlock point, unless an administrator bypasses it.
     * Region topology and the point balance are updated as a single local mutation.
     */
    public boolean unlockRegion(String id, boolean spendPoint) {
        if (!this.getPlanetConfig().regionsConfig().canUnlock(this.unlockedRegions, id)
                || (spendPoint && this.regionUnlockPoints < 1))
            return false;

        final Set<String> updated = new HashSet<>(this.unlockedRegions);
        updated.add(id);
        this.unlockedRegions = Set.copyOf(updated);
        if (spendPoint) this.regionUnlockPoints--;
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
        if (this.templateName == null) return;

        // Notify the remote event bus about the update
        final RemoteEventBus remoteEventBus = PRSkyblock.INSTANCE.getRemoteEventBus();
        remoteEventBus.post(new RemotePlanetDataUpdateEvent(RemotePlanetData.of(this)));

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