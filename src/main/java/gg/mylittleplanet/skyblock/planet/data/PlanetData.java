package gg.mylittleplanet.skyblock.planet.data;

import gg.mylittleplanet.toolkit.mongo.type.LocationData;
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
import gg.mylittleplanet.skyblock.planet.upgrade.impl.bank.PlanetBankLimitUpgradeConfig;
import gg.mylittleplanet.skyblock.planet.upgrade.impl.crops.PlanetCropsGrowthSpeedUpdateEvent;
import gg.mylittleplanet.skyblock.planet.upgrade.impl.crops.PlanetCropsGrowthSpeedUpgradeConfig;
import gg.mylittleplanet.skyblock.planet.upgrade.impl.member.PlanetMemberLimitUpgradeConfig;
import gg.mylittleplanet.skyblock.player.pet.egg.PetEgg;
import gg.mylittleplanet.skyblock.utils.ErrorLog;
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
    private int sizeUpgrade;
    private int bankLimitUpgrade;
    private int memberLimitUpgrade;
    private int cropsGrowthSpeedUpgrade;
    private int generatorCooldownReductionUpgrade;
    private int spawnerTimeReductionUpgrade;
    private @NotNull HashSet<@NotNull Booster> boosters;
    private @NotNull HashSet<@NotNull LocationData> crops;
    private @NotNull HashMap<@NotNull Integer, @NotNull SeasonalPlanetData> seasonalData;
    private @NotNull HashSet<@NotNull PetEgg> petEggs;
    private @NotNull HashSet<@NotNull PlanetOreGenerator> oreGenerators;
    private int oreGeneratorSlots;
    private int purchasedPointsToday;
    private long purchasePointTimestamp;
    private @NotNull HashSet<@NotNull LocationData> playerOwnedBlocks;
    private @NotNull HashSet<@NotNull PlanetSpawner> spawners;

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
        this.sizeUpgrade = 0;
        this.bankLimitUpgrade = 0;
        this.memberLimitUpgrade = 0;
        this.cropsGrowthSpeedUpgrade = 0;
        this.generatorCooldownReductionUpgrade = 0;
        this.spawnerTimeReductionUpgrade = 0;
        this.boosters = new HashSet<>();
        this.crops = new HashSet<>();
        this.seasonalData = new HashMap<>();
        this.petEggs = new HashSet<>();
        this.oreGenerators = new HashSet<>();
        this.oreGeneratorSlots = this.getPlanetConfig().defaultOreGeneratorSlots();
        this.playerOwnedBlocks = new HashSet<>();
        this.spawners = new HashSet<>();
    }

    public void setPlanetHomeLocation(@NotNull LocationData planetHomeLocation) {
        this.planetHomeLocation = planetHomeLocation;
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

    public <T extends PlanetPointsContext> void addPoints(@NotNull PlanetPointsSourceType source, @NotNull T context) {
        points.addPoints(this, source, context);
        this.postRemoteChange();
    }

    public void setSizeUpgrade(int sizeUpgrade) {
        this.sizeUpgrade = sizeUpgrade;
        this.postRemoteChange();
    }

    @Unmodifiable
    public @NotNull Set<@NotNull UUID> getMembersUUIDs(boolean includeOwner) {
        final Set<UUID> allMembers = new HashSet<>(members.keySet());
        if (includeOwner)
            allMembers.add(planetId); // Include the owner
        return Set.copyOf(allMembers);
    }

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

    public @NotNull PlanetConfig getPlanetConfig() {
        final PlanetConfigManager planetConfigManager = INSTANCE.getPlanetConfigManager();

        return planetConfigManager.getOrThrow(
                templateName,
                () -> new IllegalStateException("Planet config not found for template world: " + templateName)
        );
    }

    /**
     * Adds items to the binned items list with an expiration time based on the planet's bin configuration.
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

    public int getMemberLimit() {
        final PlanetConfig planetConfig = this.getPlanetConfig();
        final PlanetMemberLimitUpgradeConfig upgradeConfig = planetConfig.upgrades().memberLimitUpgrades();

        if (memberLimitUpgrade == 0)
            // If no upgrades have been applied, return the default member size limit
            return upgradeConfig.getDefaultMemberSize();

        return upgradeConfig.get(memberLimitUpgrade).maxMembers();
    }

    public void setMemberLimitUpgrade(int memberLimitUpgrade) {
        this.memberLimitUpgrade = memberLimitUpgrade;
        this.postRemoteChange();
    }

    public void upgradeMemberLimit() {
        final PlanetConfig config = this.getPlanetConfig();
        final int nextUpgrade = this.getMemberLimitUpgrade() + 1;

        if (nextUpgrade > config.upgrades().memberLimitUpgrades().getMaxUpgrade()) {
            ErrorLog.unexpectedError("Player tried to upgrade member limit but reached the maximum upgrade level. It should be checked before calling this method.");
            return;
        }

        this.setMemberLimitUpgrade(nextUpgrade);
    }

    public long getBankLimit() {
        final PlanetConfig planetConfig = this.getPlanetConfig();
        final PlanetBankLimitUpgradeConfig upgradeConfig = planetConfig.upgrades().bankLimitUpgrades();

        if (bankLimitUpgrade == 0)
            // If no upgrades have been applied, return the default bank limit
            return upgradeConfig.getDefaultBankLimit();

        return upgradeConfig.get(bankLimitUpgrade).bankLimit();
    }

    public void setBankLimitUpgrade(int bankLimitUpgrade) {
        this.bankLimitUpgrade = bankLimitUpgrade;
        this.postRemoteChange();
    }

    public void upgradeBankLimit() {
        final PlanetConfig config = this.getPlanetConfig();
        final int nextUpgrade = this.getBankLimitUpgrade() + 1;

        if (nextUpgrade > config.upgrades().bankLimitUpgrades().getMaxUpgrade()) {
            ErrorLog.unexpectedError("Player tried to upgrade bank limit but reached the maximum upgrade level. It should be checked before calling this method.");
            return;
        }

        this.setBankLimitUpgrade(nextUpgrade);
    }

    public int getCropsGrowthTickSpeed() {
        final PlanetConfig planetConfig = this.getPlanetConfig();
        final PlanetCropsGrowthSpeedUpgradeConfig upgradeConfig = planetConfig.upgrades().cropsGrowthSpeedUpgrades();

        if (cropsGrowthSpeedUpgrade == 0)
            // If no upgrades have been applied, return the default tick speed
            return upgradeConfig.getDefaultTickSpeed();

        return upgradeConfig.get(cropsGrowthSpeedUpgrade).tickSpeed();
    }

    public float getCropsGrowthMultiplier() {
        final PlanetConfig planetConfig = this.getPlanetConfig();
        final PlanetCropsGrowthSpeedUpgradeConfig upgradeConfig = planetConfig.upgrades().cropsGrowthSpeedUpgrades();

        if (cropsGrowthSpeedUpgrade == 0)
            // If no upgrades have been applied, return the default growth chance
            return upgradeConfig.getDefaultGrowthMultiplier();

        return upgradeConfig.get(cropsGrowthSpeedUpgrade).growthMultiplier();
    }

    public void setCropsGrowthSpeedUpgrade(int cropsGrowthSpeedUpgrade) {
        this.cropsGrowthSpeedUpgrade = cropsGrowthSpeedUpgrade;

        this.postRemoteChange();
        new PlanetCropsGrowthSpeedUpdateEvent(this).callEvent();
    }

    public void upgradeCropsGrowthSpeed() {
        final PlanetConfig config = this.getPlanetConfig();
        final int nextUpgrade = this.getCropsGrowthSpeedUpgrade() + 1;

        if (nextUpgrade > config.upgrades().cropsGrowthSpeedUpgrades().getMaxUpgrade()) {
            ErrorLog.unexpectedError("Player tried to upgrade crops growth speed but reached the maximum upgrade level. It should be checked before calling this method.");
            return;
        }

        this.setCropsGrowthSpeedUpgrade(nextUpgrade);
    }

    public void setGeneratorCooldownReductionUpgrade(int generatorCooldownReductionUpgrade) {
        this.generatorCooldownReductionUpgrade = generatorCooldownReductionUpgrade;
        this.postRemoteChange();
    }

    public void upgradeGeneratorCooldownReduction() {
        final PlanetConfig config = this.getPlanetConfig();
        final int nextUpgrade = this.getGeneratorCooldownReductionUpgrade() + 1;

        if (nextUpgrade > config.upgrades().generatorCooldownReductionUpgrades().getMaxUpgrade()) {
            ErrorLog.unexpectedError("Player tried to upgrade generator cooldown reduction but reached the maximum upgrade level. It should be checked before calling this method.");
            return;
        }

        this.setGeneratorCooldownReductionUpgrade(nextUpgrade);
    }

    public void setSpawnerTimeReductionUpgrade(int spawnerTimeReductionUpgrade) {
        this.spawnerTimeReductionUpgrade = spawnerTimeReductionUpgrade;
        this.postRemoteChange();
    }

    public void upgradeSpawnerTimeReductionUpgrade() {
        final PlanetConfig config = this.getPlanetConfig();
        final int nextUpgrade = this.getSpawnerTimeReductionUpgrade() + 1;

        if (nextUpgrade > config.upgrades().spawnerTimeReductionUpgrades().getMaxUpgrade()) {
            ErrorLog.unexpectedError("Player tried to upgrade spawner time reduction but reached the maximum upgrade level. It should be checked before calling this method.");
            return;
        }

        this.setSpawnerTimeReductionUpgrade(nextUpgrade);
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
            this.setPurchasedPointsToday(0);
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

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (!(obj instanceof PlanetData that)) return false;
        return planetId.equals(that.planetId);
    }

    public void postRemoteChange() {
        // Check if the data is valid - this can be null if it's used as part of a projection
        if (this.templateName == null) return;

        // Notify the remote event bus about the update
        final RemoteEventBus remoteEventBus = MLPSkyblock.INSTANCE.getRemoteEventBus();
        remoteEventBus.post(new RemotePlanetDataUpdateEvent(RemotePlanetData.of(this)));
    }
}