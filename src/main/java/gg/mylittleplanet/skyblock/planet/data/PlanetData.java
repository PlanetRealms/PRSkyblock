package gg.mylittleplanet.skyblock.planet.data;

import gg.mylittleplanet.commons.utils.TimeUtils;
import gg.mylittleplanet.morphia.annotations.Entity;
import gg.mylittleplanet.morphia.annotations.Id;
import gg.mylittleplanet.morphia.annotations.PostLoad;
import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.skyblock.booster.Booster;
import gg.mylittleplanet.skyblock.message_queue.RemoteEventBus;
import gg.mylittleplanet.skyblock.planet.bin.BinnedItem;
import gg.mylittleplanet.skyblock.planet.bin.PlanetBinConfig;
import gg.mylittleplanet.skyblock.planet.config.PlanetConfig;
import gg.mylittleplanet.skyblock.planet.config.PlanetConfigManager;
import gg.mylittleplanet.skyblock.planet.crops.PlanetCrop;
import gg.mylittleplanet.skyblock.planet.member.PlanetMember;
import gg.mylittleplanet.skyblock.planet.ore_generator.PlanetOreGenerator;
import gg.mylittleplanet.skyblock.planet.points.PlanetPoints;
import gg.mylittleplanet.skyblock.planet.points.source.PlanetPointsContext;
import gg.mylittleplanet.skyblock.planet.points.source.PlanetPointsSourceType;
import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetData;
import gg.mylittleplanet.skyblock.planet.remote.event.RemotePlanetDataUpdateEvent;
import gg.mylittleplanet.skyblock.planet.remote.event.generator.RemotePlanetGeneratorSlotModifyEvent;
import gg.mylittleplanet.skyblock.planet.season.SeasonalPlanetData;
import gg.mylittleplanet.skyblock.planet.settings.PlanetSettings;
import gg.mylittleplanet.skyblock.planet.spawners.PlanetSpawner;
import gg.mylittleplanet.skyblock.planet.upgrade.PlanetUpgrades;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import gg.mylittleplanet.skyblock.player.pet.egg.PetEgg;
import gg.mylittleplanet.toolkit.mongo.type.LocationData;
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

import java.util.*;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

/**
 * Represents the modifiable data of a planet.
 * This class is what's stored in the database for each planet when it's not in use.
 */
@Entity(value = "planets", useDiscriminator = false)
@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PUBLIC)
public class PlanetData {
    // the server currently locking this planet for editing, null if not locked
    private @Nullable String lockedBy;
    // the same UUID as the owner's player UUID
    @Id
    private @NotNull UUID planetId;
    private @NotNull String templateName;
    private @NotNull HashMap<@NotNull UUID, @NotNull LocationData> savedPlayerLocations;
    private @NotNull HashMap<@NotNull UUID, @NotNull PlanetMember> members;
    private static final int MAX_BINNED_ITEMS = 45;
    private @NotNull ArrayList<@NotNull BinnedItem> binnedItems;
    private transient final Object binnedItemsLock = new Object();
    // will be set later when the planet world is created
    private LocationData planetHomeLocation;
    private @NotNull PlanetPoints points;
    private @NotNull PlanetSettings settings;
    private long bankBalance;
    private @NotNull PlanetUpgrades upgrades;
    private @NotNull HashSet<@NotNull Booster> boosters;
    private @NotNull HashMap<@NotNull Integer, @NotNull SeasonalPlanetData> seasonalData;
    private @NotNull HashSet<@NotNull PetEgg> petEggs;
    private @NotNull HashSet<@NotNull PlanetOreGenerator> oreGenerators;
    private int oreGeneratorSlots;
    private int purchasedPointsToday;
    private long purchasePointTimestamp;
    private @NotNull HashSet<@NotNull LocationData> playerOwnedBlocks;
    private @NotNull HashSet<@NotNull PlanetSpawner> spawners;
    private @NotNull HashSet<@NotNull PlanetCrop> crops;
    private @Nullable String planetTag;
    /*
     Timestamp of the last activity by any member (including owner) on the planet.
     Currently only updated if member joins/quits the planet.
     If we need more granularity, we can update it on other actions too.
    */
    private long lastMemberActivityTimestamp;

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
        this.boosters = new HashSet<>();
        this.crops = new HashSet<>();
        this.seasonalData = new HashMap<>();
        this.petEggs = new HashSet<>();
        this.oreGenerators = new HashSet<>();
        this.oreGeneratorSlots = this.getPlanetConfig().defaultOreGeneratorSlots();
        this.playerOwnedBlocks = new HashSet<>();
        this.spawners = new HashSet<>();
        this.crops = new HashSet<>();
    }

    /**
     * Sets the planet home location and updates it on remote servers.
     * @param planetHomeLocation Location data
     */
    public void setPlanetHomeLocation(@NotNull LocationData planetHomeLocation) {
        this.planetHomeLocation = planetHomeLocation;
        this.postRemoteChange();
    }

    /**
     * Sets the planet tag and updates it on remote servers.
     * @param planetTag Planet tag, can be null
     */
    public void setPlanetTag(@Nullable String planetTag) {
        this.planetTag = planetTag;
        this.postRemoteChange();
    }

    /**
     * Adds a booster to this planet and updates it on remote servers.
     * @param booster Booster to add
     */
    public void addBooster(@NotNull Booster booster) {
        this.boosters.add(booster);
        this.postRemoteChange();
    }

    /**
     * Removes a booster by ID. If modified, it'll update it on remote servers.
     * @param boosterId Booster ID
     */
    public void removeBooster(@NotNull UUID boosterId) {
        final boolean result = this.boosters.removeIf(booster -> booster.getUuid().equals(boosterId));
        if (result)
            this.postRemoteChange();
    }

    /**
     * Add points to this planet and updates it on remote servers.
     * @param source Planet source type
     * @param context Point context
     */
    public <T extends PlanetPointsContext> void addPoints(@NotNull PlanetPointsSourceType source, @NotNull T context) {
        points.addPoints(this, source, context);
        this.postRemoteChange();
    }

    /**
     * Get a set of member UUIDs.
     * @param includeOwner Whether it should include the owner ID
     * @return An unmodifiable set with the member UUIDs, and owner if requested
     */
    @Unmodifiable
    public @NotNull Set<@NotNull UUID> getMembersUUIDs(boolean includeOwner) {
        final Set<UUID> allMembers = new HashSet<>(members.keySet());
        if (includeOwner)
            allMembers.add(planetId); // Include the owner
        return Set.copyOf(allMembers);
    }

    /**
     * Get all online players on this server. Does not include remote players.
     * @param includeOwner Whether it should include the owner
     * @return A set of online members, and owner if requested.
     */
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
        return onlineMembers;
    }

    /**
     * Get a list of online member UUIDs. This does include remote players, as the method name implies.
     * @param includeOwner Whether it should include the owner UUID
     * @return A set of online member UUIDs, and owner if requested
     */
    public @NotNull Set<@NotNull UUID> getRemoteOnlineMembers(boolean includeOwner) {
        final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();

        final Set<UUID> onlineMembers = new HashSet<>();
        for (UUID memberId : this.getMembersUUIDs(includeOwner))
            if (playerManager.isOnline(memberId))
                onlineMembers.add(memberId);

        if (includeOwner)
            if (playerManager.isOnline(this.planetId))
                onlineMembers.add(this.planetId);

        return onlineMembers;
    }

    /**
     * Get the planet config for this planet.
     * @return Planet config
     */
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

        this.postRemoteChange();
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

    /**
     * Withdraw from the planet bank. If valid, it'll update it on remote servers.
     * @param amount Amount to withdraw
     * @return True if the amount is valid (more than 0, and is equal or less than the bank balance), false otherwise
     */
    public boolean withdrawFromBank(long amount) {
        if (amount <= 0 || bankBalance < amount) return false;

        this.setBankBalance(this.getBankBalance() - amount);
        this.postRemoteChange();
        return true;
    }

    /**
     * Deposit into the planet bank.
     * @param amount Amount to deposit
     * @return True if the amount is valid (more than 0), false otherwise
     */
    public boolean depositToBank(long amount) {
        if (amount <= 0) return false;

        this.setBankBalance(this.getBankBalance() + amount);
        this.postRemoteChange();
        return true;
    }

    /**
     * Sets the bank balance and updates it on the remote servers.
     * @param amount Bank balance to set
     * @implNote This does not check if the amount is valid.
     */
    public void setBankBalance(long amount) {
        this.bankBalance = amount;
        this.postRemoteChange();
    }

    /**
     * Modify the generator slots of the planet.
     * @param operation Operation to use
     * @param slots Slots to use
     */
    public void modifySlots(@NotNull RemotePlanetGeneratorSlotModifyEvent.ModifyOperation operation, int slots) {
        switch (operation) {
            case ADD -> this.oreGeneratorSlots += slots;
            case SET -> this.oreGeneratorSlots = slots;
            case REMOVE -> this.oreGeneratorSlots -= Math.min(slots, this.oreGeneratorSlots);
        }
    }

    /**
     * This method checks the timestamp for purchased points, and sets template name in upgrades.
     * Called after the data is loaded, but before it's returned to the manager.
     * @implNote Do not call this manually! It'll be called by Morphia automatically.
     */
    @PostLoad
    void postPlanetLoad() {
        if (System.currentTimeMillis() >= this.getPurchasePointTimestamp())
            this.purchasedPointsToday = 0;

        // if this is a projection, upgrades can be null
        if (this.templateName != null)
            this.upgrades.setTemplateName(templateName);
    }

    /**
     * Purchase a bonus point and updates it on the remote servers.
     * @param points Points to purchase
     */
    public void purchasePoint(int points) {
        this.purchasePointTimestamp = TimeUtils.getNextDayStartTimestamp();
        this.purchasedPointsToday += points;

        this.points.addBonusPoints(points);
        this.postRemoteChange();
    }

    /**
     * Sets the amount of purchased points today, and updates it on the remote servers.
     * @param purchasedPointsToday Amount of purchased points
     */
    public void setPurchasedPointsToday(int purchasedPointsToday) {
        this.purchasedPointsToday = purchasedPointsToday;
        this.postRemoteChange();
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (!(obj instanceof PlanetData that)) return false;
        return planetId.equals(that.planetId);
    }

    /**
     * This method propagates any changes to the remote servers.
     */
    @SuppressWarnings("ConstantValue")
    public void postRemoteChange() {
        // Check if the data is valid - this can be null if it's used as part of a projection
        if (this.templateName == null) return;

        // Notify the remote event bus about the update
        final RemoteEventBus remoteEventBus = MLPSkyblock.INSTANCE.getRemoteEventBus();
        remoteEventBus.post(new RemotePlanetDataUpdateEvent(RemotePlanetData.of(this)));
    }
}