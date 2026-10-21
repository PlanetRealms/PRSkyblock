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
import com.planetrealms.skyblock.planet.ore_generator.PlanetOreGenerator;
import com.planetrealms.skyblock.planet.points.PlanetPoints;
import com.planetrealms.skyblock.planet.points.source.PlanetPointsContext;
import com.planetrealms.skyblock.planet.points.source.PlanetPointsSourceType;
import com.planetrealms.skyblock.planet.remote.RemotePlanetData;
import com.planetrealms.skyblock.planet.remote.event.RemotePlanetDataUpdateEvent;
import com.planetrealms.skyblock.planet.remote.event.generator.RemotePlanetGeneratorSlotModifyEvent;
import com.planetrealms.skyblock.planet.season.SeasonalPlanetData;
import com.planetrealms.skyblock.planet.settings.PlanetSettings;
import com.planetrealms.skyblock.planet.spawners.PlanetSpawner;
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
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.Unmodifiable;
import org.jetbrains.annotations.UnmodifiableView;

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
public class PlanetData implements PlanetUpgradeView {
    private static final int MAX_BINNED_ITEMS = 45;

    // the server currently locking this planet for editing, null if not locked
    @Getter
    @Setter
    private @Nullable String lockedBy;
    // the same UUID as the owner's player UUID
    @Id
    @Getter
    private UUID planetId;
    @Getter
    private String templateName;
    private HashMap<@NotNull UUID, @NotNull LocationData> savedPlayerLocations;
    private HashMap<@NotNull UUID, @NotNull PlanetMember> members;
    private ArrayList<@NotNull BinnedItem> binnedItems;
    private transient final Object binnedItemsLock = new Object();
    @Getter
    private LocationData planetHomeLocation;  // will be set later when the planet world is created
    @Getter
    private PlanetPoints points;
    @Getter
    private PlanetSettings settings;
    @Getter
    private long bankBalance;
    // no getter here! Should only be accessed through wrapper methods to ensure modifications are tracked and remote updates are posted.
    private PlanetUpgrades upgrades;
    // Persistent region ownership. The computed border is never saved.
    @Unmodifiable
    private volatile @NotNull Set<@NotNull String> unlockedRegions = Set.of();
    private @NotNull Set<@NotNull Booster> boosters = Sets.newConcurrentHashSet();
    private HashMap<@NotNull Integer, @NotNull SeasonalPlanetData> seasonalData;
    private @NotNull Set<@NotNull PetEgg> petEggs = Sets.newConcurrentHashSet();
    private @NotNull Set<@NotNull PlanetOreGenerator> oreGenerators = Sets.newConcurrentHashSet();
    @Getter
    private int oreGeneratorSlots;
    @Getter
    private int purchasedPointsToday;
    @Getter
    private long purchasePointTimestamp;
    private @NotNull Set<@NotNull LocationData> playerOwnedBlocks = Sets.newConcurrentHashSet();
    private @NotNull Set<@NotNull PlanetSpawner> spawners = Sets.newConcurrentHashSet();
    private @NotNull Set<@NotNull PlanetCrop> crops = Sets.newConcurrentHashSet();
    @Getter
    private @Nullable String planetTag;
    /*
     Timestamp of the last activity by any member (including owner) on the planet.
     Currently only updated if member joins/quits the planet.
     If we need more granularity, we can update it on other actions too.
    */
    @Getter
    private long lastMemberActivityTimestamp;
    private final @Transient
    @NotNull Set<@NotNull Player> playersInWorld = Sets.newConcurrentHashSet();
    private @NotNull Set<@NotNull UUID> bannedVisitors = Sets.newConcurrentHashSet();

    public PlanetData(@NotNull UUID planetId, @NotNull String templateName) {
        this.planetId = planetId;
        this.templateName = templateName;
        this.savedPlayerLocations = new HashMap<>();
        this.members = new HashMap<>();
        this.binnedItems = new ArrayList<>();
        this.planetHomeLocation = null;
        this.points = new PlanetPoints();
        this.settings = new PlanetSettings(new HashMap<>());
        this.bankBalance = 0;
        this.upgrades = new PlanetUpgrades(templateName);
        this.unlockedRegions = Set.of(this.getPlanetConfig().regions().startingRegion());
        this.seasonalData = new HashMap<>();
        this.oreGeneratorSlots = this.getPlanetConfig().defaultOreGeneratorSlots();
    }

    public void savePlayerLocation(@NotNull UUID playerId, @NotNull LocationData locationData) {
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
    void removeSavedPlayerLocation(@NotNull UUID playerId) {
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
    public @NotNull Map<@NotNull UUID, @NotNull LocationData> getSavedPlayerLocations() {
        return Collections.unmodifiableMap(savedPlayerLocations);
    }

    public void addMember(@NotNull UUID memberId, @NotNull PlanetMember planetMember) {
        this.members.put(memberId, planetMember);
        this.postRemoteChange();
    }

    /**
     * Removes a member from the planet's member list.
     * This method is package-private to restrict access to the PlanetDataManager.
     * It also triggers a remote change notification to update other servers about the member removal.
     */
    void removeMember(@NotNull UUID memberId) {
        this.members.remove(memberId);
        this.postRemoteChange();
    }

    @UnmodifiableView
    public @NotNull Map<@NotNull UUID, @NotNull PlanetMember> getMembers() {
        return Collections.unmodifiableMap(members);
    }

    @Unmodifiable
    public @NotNull Set<@NotNull UUID> getMembersUUIDs(boolean includeOwner) {
        if (!includeOwner) return
                Set.copyOf(members.keySet());
        final Set<UUID> allMembers = new HashSet<>(members.size() + 1);
        allMembers.addAll(members.keySet());
        allMembers.add(planetId);
        return Set.copyOf(allMembers);
    }

    @Unmodifiable
    public @NotNull Set<@NotNull Player> getOnlineMembers(boolean includeOwner) {
        final Set<Player> onlineMembers = new HashSet<>();
        for (UUID memberId : this.getMembersUUIDs(includeOwner)) {
            final Player onlinePlayer = Bukkit.getPlayer(memberId);
            if (onlinePlayer == null) continue;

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
    public @NotNull Set<@NotNull UUID> getRemoteOnlineMembers(boolean includeOwner) {
        final PRPlayerManager playerManager = INSTANCE.getPlayerManager();

        final Set<UUID> onlineMembers = new HashSet<>();
        for (UUID memberId : this.getMembersUUIDs(includeOwner))
            if (playerManager.isOnline(memberId))
                onlineMembers.add(memberId);

        if (includeOwner)
            if (playerManager.isOnline(this.planetId))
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
    public boolean removeBinnedItem(@NotNull BinnedItem item) {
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
    public boolean removeBinnedItems(@NotNull Collection<@NotNull BinnedItem> items) {
        boolean removed;
        synchronized (binnedItemsLock) {
            removed = binnedItems.removeAll(items);
        }
        // postRemoteChange not needed as bin can also be accessed while on the planet
        return removed;
    }

    /**
     * Retrieves an unmodifiable set of the current binned items.
     * This method is synchronized to ensure thread safety when accessing the binned items list.
     *
     * @return An unmodifiable set of binned items.
     * @implNote Should be run asynchronously to avoid blocking the main thread.
     */
    @Unmodifiable
    public @NotNull Set<@NotNull BinnedItem> getBinnedItems() {
        synchronized (binnedItemsLock) {
            return Set.copyOf(binnedItems);
        }
    }

    public void addPlayerToWorld(@NotNull Player player) {
        this.playersInWorld.add(player);
        this.postRemoteChange();
    }

    public void removePlayerFromWorld(@NotNull Player player) {
        this.playersInWorld.remove(player);
        this.postRemoteChange();
    }

    @Unmodifiable
    public @NotNull Set<@NotNull Player> getPlayersInWorld() {
        return Collections.unmodifiableSet(this.playersInWorld);
    }

    public void banVisitor(@NotNull UUID visitorId) {
        this.bannedVisitors.add(visitorId);
        this.postRemoteChange();
    }

    public void unBanVisitor(@NotNull UUID visitorId) {
        this.bannedVisitors.remove(visitorId);
        this.postRemoteChange();
    }

    @Unmodifiable
    public @NotNull Set<@NotNull UUID> getBannedVisitors() {
        return Collections.unmodifiableSet(this.bannedVisitors);
    }

    /**
     * Gets the set of visitors currently in the planet's world.
     * Visitors are defined as players who are in the world but are not members of the planet.
     *
     * @return An unmodifiable set of players who are visitors in the planet's world.
     */
    @Unmodifiable
    public @NotNull Set<@NotNull Player> getVisitors() {
        final Set<UUID> memberUUIDs = this.getMembersUUIDs(true);
        return this.getPlayersInWorld().stream()
                .filter(player -> !memberUUIDs.contains(player.getUniqueId()))
                .collect(Collectors.toUnmodifiableSet());
    }

    public void setPlanetHomeLocation(@NotNull LocationData planetHomeLocation) {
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


    public void addBooster(@NotNull Booster booster) {
        this.boosters.add(booster);
        this.postRemoteChange();
    }

    public void removeBooster(@NotNull UUID boosterId) {
        final boolean result = this.boosters.removeIf(booster -> booster.getUuid().equals(boosterId));
        if (result)
            this.postRemoteChange();
    }

    @Unmodifiable
    public @NotNull Set<@NotNull Booster> getBoosters() {
        return Collections.unmodifiableSet(boosters);
    }

    public void addSeasonalData(int seasonNumber, @NotNull SeasonalPlanetData data) {
        this.seasonalData.put(seasonNumber, data);
        this.postRemoteChange();
    }

    @Unmodifiable
    public @NotNull Map<@NotNull Integer, @NotNull SeasonalPlanetData> getSeasonalData() {
        return Map.copyOf(seasonalData);
    }

    public void addPetEgg(@NotNull PetEgg petEgg) {
        this.petEggs.add(petEgg);
        // postRemote not needed because it's not in RemotePlanetData
    }

    public void removePetEgg(@NotNull PetEgg petEgg) {
        this.petEggs.remove(petEgg);
        // postRemote not needed because it's not in RemotePlanetData
    }

    @Unmodifiable
    public @NotNull Set<@NotNull PetEgg> getPetEggs() {
        return Collections.unmodifiableSet(petEggs);
    }

    public void addOreGenerator(@NotNull PlanetOreGenerator oreGenerator) {
        this.oreGenerators.add(oreGenerator);
        // postRemote not needed because it's not in RemotePlanetData
    }

    public void removeOreGenerator(@NotNull PlanetOreGenerator oreGenerator) {
        this.oreGenerators.remove(oreGenerator);
        // postRemote not needed because it's not in RemotePlanetData
    }

    @Unmodifiable
    public @NotNull Set<@NotNull PlanetOreGenerator> getOreGenerators() {
        return Collections.unmodifiableSet(oreGenerators);
    }

    public <T extends PlanetPointsContext> void addPoints(@NotNull PlanetPointsSourceType source, @NotNull T context) {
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

    public @NotNull PlanetConfig getPlanetConfig() {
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
    public void addItemsToBin(@NotNull ItemStack @NotNull ... itemStacks) {
        final PlanetConfig planetConfig = this.getPlanetConfig();
        final PlanetBinConfig planetBinConfig = planetConfig.bin();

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
    public void addItemsToBin(@NotNull BinnedItem @NotNull ... items) {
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

    public void modifySlots(@NotNull RemotePlanetGeneratorSlotModifyEvent.ModifyOperation operation, int slots) {
        switch (operation) {
            case ADD -> this.oreGeneratorSlots += slots;
            case SET -> this.oreGeneratorSlots = slots;
            case REMOVE -> this.oreGeneratorSlots -= Math.min(slots, this.oreGeneratorSlots);
        }
    }

    @PostLoad
    void postPlanetLoad() {
        if (System.currentTimeMillis() >= this.getPurchasePointTimestamp())
            this.purchasedPointsToday = 0;

        // if this is a projection, upgrades can be null
        if (this.templateName != null && this.upgrades != null)
            this.upgrades.setTemplateName(this.templateName);
    }

    /*
     * Done this way to avoid exposing the internal upgrades map directly, which could lead to unintended modifications.
     */
    public boolean upgrade(@NotNull PlanetUpgrade upgrade) {
        if (upgrade == PlanetUpgrade.LEVEL) return false;
        final boolean upgraded = this.upgrades.upgrade(upgrade);
        if (upgraded) 
            this.postRemoteChange();
        return upgraded;
    }
    
    @Unmodifiable
    public @NotNull Map<@NotNull PlanetUpgrade, @NotNull Integer> getUpgradesMap() {
        return this.upgrades.getUpgradesMap();
    }

    @Override
    public int getUpgradeLevel(@NotNull final PlanetUpgrade upgrade) {
        return upgrade == PlanetUpgrade.LEVEL
                ? this.unlockedRegions.size()
                : this.upgrades.getUpgradeLevel(upgrade);
    }

    /**
     * Return the actual persisted unlocked-region state.
     *
     * PlanetUpgradeView's default implementation is only for config-only
     * views and always returns the starting region. Without this override,
     * callers such as region commands, GUI snapshots, remote synchronization
     * and locked-region markers all see stale starting-region-only data.
     *
     * The field is replaced with an immutable snapshot on each mutation.
     * Defensive copying also protects against mutable collections restored
     * by persistence.
     */
    @Override
    @Unmodifiable
    public @NotNull Set<@NotNull String> getUnlockedRegions() {
        return Set.copyOf(this.unlockedRegions);
    }

    @Override
    public @NotNull PlanetBorder getPlanetBorder() {
        return this.getPlanetConfig().regions().border(this.unlockedRegions);
    }

    /**
     * The only mutation path for region ownership. Directed unlock links are
     * enforced even for administrative unlocks; requirements are checked by
     * the caller unless explicitly bypassed.
     */
    public boolean unlockRegion(@NotNull String id) {
        if (!this.getPlanetConfig().regions().canUnlock(this.unlockedRegions, id))
            return false;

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
    public boolean lockRegion(@NotNull String id) {
        final var regions = this.getPlanetConfig().regions();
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

    public void addPlayerOwnedBlock(@NotNull LocationData locationData) {
        this.playerOwnedBlocks.add(locationData);
        // postRemote not needed because it's not in RemotePlanetData
    }

    public void removePlayerOwnedBlock(@NotNull LocationData locationData) {
        this.playerOwnedBlocks.remove(locationData);
        // postRemote not needed because it's not in RemotePlanetData
    }

    @Unmodifiable
    public @NotNull Set<@NotNull LocationData> getPlayerOwnedBlocks() {
        return Collections.unmodifiableSet(playerOwnedBlocks);
    }

    public void addSpawner(@NotNull PlanetSpawner spawner) {
        this.spawners.add(spawner);
        // postRemote not needed because it's not in RemotePlanetData
    }

    public void removeSpawner(@NotNull PlanetSpawner spawner) {
        this.spawners.remove(spawner);
        // postRemote not needed because it's not in RemotePlanetData
    }

    @Unmodifiable
    public @NotNull Set<@NotNull PlanetSpawner> getSpawners() {
        return Collections.unmodifiableSet(spawners);
    }

    public void addCrop(@NotNull PlanetCrop crop) {
        this.crops.add(crop);
        // postRemote not needed because it's not in RemotePlanetData
    }

    public void removeCrop(@NotNull PlanetCrop crop) {
        this.crops.remove(crop);
        // postRemote not needed because it's not in RemotePlanetData
    }

    @Unmodifiable
    public @NotNull Set<@NotNull PlanetCrop> getCrops() {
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