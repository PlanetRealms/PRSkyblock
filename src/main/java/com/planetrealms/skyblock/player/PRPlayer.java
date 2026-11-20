package com.planetrealms.skyblock.player;

import com.google.common.collect.Sets;
import com.planetrealms.commons.utils.ColorUtils;
import com.planetrealms.morphia.annotations.Entity;
import com.planetrealms.morphia.annotations.Id;
import com.planetrealms.morphia.annotations.Indexed;
import com.planetrealms.morphia.annotations.Transient;
import com.planetrealms.protocol.location.LocationData;
import com.planetrealms.protocol.server.ProtocolServerType;
import com.planetrealms.skyblock.PRSkyblock;
import com.planetrealms.skyblock.auction_house.AuctionHouseItem;
import com.planetrealms.skyblock.auction_house.config.AuctionHouseConfig;
import com.planetrealms.protocol.booster.ProtocolBooster;
import com.planetrealms.skyblock.booster.BoosterManager;
import com.planetrealms.protocol.booster.BoosterType;
import com.planetrealms.skyblock.config.PRMessages;
import com.planetrealms.skyblock.economy.PREconomyType;
import com.planetrealms.skyblock.player.attribute.PlayerAttributes;
import com.planetrealms.skyblock.player.death.PlayerDeath;
import com.planetrealms.skyblock.player.deferred_messages.DeferredMessage;
import com.planetrealms.skyblock.player.deferred_messages.PlayerDeferredMessagesManager;
import com.planetrealms.skyblock.player.filter.PlayerFilter;
import com.planetrealms.skyblock.player.home.PlayerHome;
import com.planetrealms.skyblock.player.lost_items.LostItem;
import com.planetrealms.skyblock.player.lost_items.PlayerLostItemsConfig;
import com.planetrealms.skyblock.player.momentum.MomentumData;
import com.planetrealms.skyblock.player.pet.PlayerPet;
import com.planetrealms.skyblock.player.pet.egg.PetEgg;
import com.planetrealms.skyblock.player.pet.PlayerPetInstance;
import com.planetrealms.skyblock.player.remote.RemotePlayerData;
import com.planetrealms.skyblock.player.variable.PlayerVariablesConfig;
import com.planetrealms.skyblock.player.remote.communication.PlayerDataModifyNotification;
import com.planetrealms.skyblock.player.vault.PlayerVault;
import com.planetrealms.protocol.communication.BackendCommunicator;
import com.planetrealms.toolkit.utils.ItemStackUtils;
import lombok.*;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bson.types.ObjectId;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.Unmodifiable;
import org.jetbrains.annotations.UnmodifiableView;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

/**
 * Represents a player storing persistent data like currencies, homes,
 * pets, boosters, and server state across sessions.
 *
 * <p><strong>Remote Synchronization:</strong> Fields mirrored in {@link RemotePlayerData} should use manual
 * setters that invoke {@link #postRemoteChange()} to emit {@link PlayerDataModifyNotification}. Getters should return
 * unmodifiable snapshots (e.g., {@code Map.copyOf(currencies)}) to prevent external mutation without events.</p>
 *
 * <p><strong>Local Fields:</strong> Transient or server-specific fields (e.g., spawned pets, AFK status)
 * can use Lombok setters for direct access, without remote events.</p>
 *
 * <p>Critical logic should use atomic operations (e.g., {@link #modifyCurrencySafely(PREconomyType, long)})
 *
 * @see RemotePlayerData
 */
@Entity(value = "players", useDiscriminator = false)
@AllArgsConstructor
@NoArgsConstructor(access = AccessLevel.PUBLIC)
@Getter

// FIXME learn to use volatile and figure out whether to use them here
public class PRPlayer {
    @Id
    private @NotNull UUID playerId;
    // player name is always set again on each player join
    /**
     * The player's last known name.
     * <p>
     * Updated whenever the player joins. If the name becomes associated with a
     * different player, this value is cleared until a new name is established
     * for this player.
     * </p>
     *
     * <p>May be {@code null} if the player's previously known name has been
     * claimed by another player.</p>
     */
    @Indexed
    @Setter
    private @Nullable String playerName;
    // The planet the player is a member of, if any. This is used to determine which planet's boosters and other perks apply to the player.
    private @Nullable UUID memberPlanet;
    /**
     * Permanent per-planet region-introduction acknowledgements. Used only by
     * configs that request first-visit-only introduction messages.
     */
    @Getter(AccessLevel.NONE)
    private Set<String> seenRegionIntroductions = new HashSet<>();

    public boolean markRegionIntroductionSeen(UUID planetId, String regionId) {
        if (seenRegionIntroductions == null) seenRegionIntroductions = new HashSet<>();
        if (!seenRegionIntroductions.add(planetId + ":" + regionId)) return false;
        this.postRemoteChange();
        return true;
    }

    /** Persisted region objectives selected for display in bossbars. */
    @Getter(AccessLevel.NONE)
    private Set<String> trackedRegionRequirements = new LinkedHashSet<>();

    @UnmodifiableView
    public Set<String> getTrackedRegionRequirements() {
        if (this.trackedRegionRequirements == null) this.trackedRegionRequirements = new LinkedHashSet<>();
        return Collections.unmodifiableSet(this.trackedRegionRequirements);
    }

    public boolean toggleTrackedRegionRequirement(String key) {
        if (trackedRegionRequirements == null) trackedRegionRequirements = new LinkedHashSet<>();
        final boolean added;
        if (trackedRegionRequirements.remove(key)) added = false;
        else {
            trackedRegionRequirements.add(key);
            added = true;
        }
        this.postRemoteChange();
        return added;
    }
    private @NotNull ConcurrentHashMap<@NotNull PREconomyType, @NotNull Long> currencies = new ConcurrentHashMap<>();
    private long firstLoginTimestamp;
    // is saved on player quit
    @Setter
    private long lastSeenTimestamp;
    @Setter
    private long totalPlayTimeMillis;
    private @NotNull Set<@NotNull PlayerHome> homes = Sets.newConcurrentHashSet();
    private @NotNull ConcurrentHashMap<@NotNull Integer, @NotNull PlayerVault> vaults = new ConcurrentHashMap<>();
    @Getter(value = AccessLevel.NONE)
    private @NotNull Set<@NotNull AuctionHouseItem> expiredAuctionItems = Sets.newConcurrentHashSet();
    private @NotNull Set<@NotNull UUID> blockedPlayers = Sets.newConcurrentHashSet();
    /**
     * Stores all the boosters for the player, excluding global ones. Note that this should not be used externally.
     */
    @Getter(value = AccessLevel.NONE)
    private @NotNull Set<@NotNull ProtocolBooster> boosters = Sets.newConcurrentHashSet();
    private transient boolean afk = false;
    private @NotNull Set<@NotNull LostItem> lostItems = Sets.newConcurrentHashSet();
    private @NotNull ConcurrentHashMap<@NotNull Integer, @NotNull PlayerPet> slottedPets = new ConcurrentHashMap<>();
    private @NotNull ConcurrentHashMap<@NotNull Integer, @NotNull PetEgg> slottedEggs = new ConcurrentHashMap<>();
    @Setter
    private transient @Nullable PlayerPetInstance spawnedPet = null;
    @Setter
    private int spawnedPetSlot = -1;
    private @NotNull MomentumData momentumData = new MomentumData();
    // Existing persisted glowId now represents the selected color (red, rainbow, etc.).
    @Setter
    private @Nullable String glowId;
    // Null means no visibility animation, i.e. continuously visible.
    @Setter
    private @Nullable String glowAnimationId;
    @Setter
    private @Nullable ProtocolServerType lastServerType;
    private @NotNull ConcurrentHashMap<@NotNull ProtocolServerType, @NotNull LocationData> lastSeenLocations = new ConcurrentHashMap<>();
    private @NotNull ConcurrentHashMap<@NotNull String, @NotNull Long> lastKitUsage = new ConcurrentHashMap<>();
    @Getter(AccessLevel.NONE)
    private @NotNull ConcurrentHashMap<@NotNull String, @NotNull Integer> crateShards = new ConcurrentHashMap<>();
    @Getter(AccessLevel.NONE)
    private @NotNull Set<@NotNull String> collectedCrateRewards = Sets.newConcurrentHashSet();
    @Setter
    private boolean paymentsEnabled = true;
    @Setter
    private boolean tpaEnabled = true;
    private @NotNull ConcurrentHashMap<@NotNull Integer, @NotNull PlayerFilter> itemFilters = new ConcurrentHashMap<>();
    @Setter
    private int currentItemFilter;
    @Setter
    private @Nullable PlayerDeath lastDeathData = null;
    private transient final @NotNull PlayerAttributes attributes = new PlayerAttributes();
    @Getter(AccessLevel.NONE)
    private volatile @NotNull ConcurrentHashMap<@NotNull String, @NotNull String> playerVariables = new ConcurrentHashMap<>();
    @Setter
    private boolean teamChatEnabled;
    private @Transient
    @NotNull Set<@NotNull UUID> spyingPlayers = Sets.newConcurrentHashSet();
    @Setter
    private @Transient
    @Nullable UUID lastMessageSender;
    /**
     * True ONLY if the player just logged into the network.
     * Reset to false upon any cross-server switch.
     * <p>
     * These values are here to provide access to other events that need them,
     * as they're only available in the load request RPC listener,
     * and by the time the player actually logins, the values were already used and discarded.
     * <p>
     * This is the better solution compared to a short-term cache,
     * since it avoids timing issues from the expiration time.
     */
    @Setter
    private transient boolean initialJoin = false;
    /**
     * True ONLY if this is the first time the player has EVER joined.
     * <p>
     * These values are here to provide access to other events that need them,
     * as they're only available in the load request RPC listener,
     * and by the time the player actually logins, the values were already used and discarded.
     * <p>
     * This is the better solution compared to a short-term cache,
     * since it avoids timing issues from the expiration time.
     */
    private transient boolean firstJoin = false;

    public PRPlayer(@NotNull UUID playerId) {
        this.playerId = playerId;
        this.playerName = null; // Player name will be set on join
        this.firstLoginTimestamp = System.currentTimeMillis();
        this.lastSeenTimestamp = System.currentTimeMillis();
        this.firstJoin = true;
    }

    public int getCrateShards(@NotNull String crateId) {
        return this.crateShards.getOrDefault(crateId, 0);
    }

    public void setCrateShards(@NotNull String crateId, int shards) {
        if (shards < 0)
            throw new IllegalArgumentException("Crate shards cannot be negative");
        this.crateShards.put(crateId, shards);
    }

    public boolean hasCollectedCrateReward(@NotNull String crateId, @NotNull String rewardId) {
        return this.collectedCrateRewards.contains(crateId + ":" + rewardId);
    }

    public void collectCrateReward(@NotNull String crateId, @NotNull String rewardId) {
        this.collectedCrateRewards.add(crateId + ":" + rewardId);
    }

    public void resetCollectedCrateRewards(@NotNull String crateId) {
        this.collectedCrateRewards.removeIf(id -> id.startsWith(crateId + ":"));
    }

    public @Nullable PlayerFilter getCurrentFilter() {
        return this.itemFilters.get(this.currentItemFilter);
    }

    public void addExpiredItem(@NotNull AuctionHouseItem item) {
        if (this.expiredAuctionItems.contains(item)) return;

        this.expiredAuctionItems.add(item.withExpireTimestamp(
                System.currentTimeMillis() + AuctionHouseConfig.COLLECTION_BIN_TIME.get()
        ));
    }

    /**
     * Arbitrary, persistent string values used by cosmetics and other integrations.
     * A null map is tolerated for player documents saved before this field existed.
     */
    @Unmodifiable
    public @NotNull Map<String, String> getPlayerVariables() {
        return this.playerVariables.entrySet().stream()
                .filter(entry -> PlayerVariablesConfig.isDefined(entry.getKey()))
                .collect(Collectors.toUnmodifiableMap(Map.Entry::getKey, Map.Entry::getValue));
    }

    /**
     * Returns a stored override, or its configured default when no override exists.
     * Undefined keys return null.
     */
    public @Nullable String getPlayerVariable(@NotNull String key) {
        final String defaultValue = PlayerVariablesConfig.getDefaultValue(key);
        if (defaultValue == null) return null;

        return this.playerVariables.getOrDefault(key, defaultValue);
    }

    public void setPlayerVariable(@NotNull String key, @NotNull String value) {
        if (!PlayerVariablesConfig.isDefined(key))
            throw new IllegalArgumentException("Undefined player variable: " + key);

        if (!Objects.equals(this.playerVariables.put(key, value), value))
            this.postRemoteChange();
    }

    public void removePlayerVariable(@NotNull String key) {
        if (!PlayerVariablesConfig.isDefined(key))
            throw new IllegalArgumentException("Undefined player variable: " + key);

        if (this.playerVariables.remove(key) != null)
            this.postRemoteChange();
    }

    @UnmodifiableView
    public @NotNull Set<@NotNull UUID> getBlockedPlayers() {
        return Collections.unmodifiableSet(this.blockedPlayers);
    }

    public boolean isSpying(@NotNull UUID playerId) {
        return this.spyingPlayers.contains(playerId);
    }

    public void addBlockedPlayer(@NotNull UUID uuid) {
        this.blockedPlayers.add(uuid);
        this.postRemoteChange();
    }

    public void removeBlockedPlayer(@NotNull UUID uuid) {
        this.blockedPlayers.remove(uuid);
        this.postRemoteChange();
    }

    @UnmodifiableView
    public @NotNull Map<@NotNull PREconomyType, @NotNull Long> getCurrencies() {
        return Collections.unmodifiableMap(this.currencies);
    }

    /**
     * Modifies the player's currency safely by the given delta.
     * This method ensures that the currency value does not underflow or overflow.
     *
     * @param economyType The type of economy to modify.
     * @param delta       The amount to modify the currency by (can be positive or negative).
     * @return The new currency value after modification.
     */
    public long modifyCurrencySafely(@NotNull PREconomyType economyType, long delta) {
        // Atomically compute new value in the map and avoid race conditions.
        this.currencies.compute(economyType, (_, curr) -> {
            long current = (curr == null) ? 0L : curr;
            long newVal;
            try {
                newVal = Math.addExact(current, delta);
                // Prevent negative balances (underflow or excessive subtraction)
                if (newVal < 0L) newVal = 0L;
            } catch (ArithmeticException ex) {
                // Overflow occurred: clamp
                newVal = (delta > 0) ? Long.MAX_VALUE : 0L;
            }
            return newVal;
        });

        long newValue = this.currencies.getOrDefault(economyType, 0L);
        this.postRemoteChange();
        return newValue;
    }

    public void setCurrency(@NotNull PREconomyType economyType, long value) {
        this.currencies.put(economyType, value);
        this.postRemoteChange();
    }

    public long getCurrency(@NotNull PREconomyType economyType) {
        return this.currencies.getOrDefault(economyType, 0L);
    }

    public void setMemberPlanet(@NotNull UUID planetId) {
        this.memberPlanet = planetId;
        INSTANCE.getPlayerManager().setPlayerPlanetId(playerId, planetId);
        this.postRemoteChange();
    }

    public void removeMemberPlanet() {
        this.memberPlanet = null;
        INSTANCE.getPlayerManager().setPlayerPlanetId(playerId, playerId);
        this.postRemoteChange();
    }

    /**
     * This method should be called only internally. All changes to the data here should be done through public methods only here.
     * If there is a case where we need to run this externally, then the structure is most likely broken and there should be a method
     * added here instead for the modification.
     * This is to ensure that all modifications are properly synchronized and events are posted when necessary.
     */
    private void postRemoteChange() {
        /*
         Don't post remote changes if player is not online
         This can happen when we do a modification on an offline player and we don't need to notify other servers about it
        */
        if (Bukkit.getPlayer(this.playerId) == null) return;

        final BackendCommunicator communicator = INSTANCE.getCommunicator();
        communicator.broadcast(new PlayerDataModifyNotification(RemotePlayerData.of(this)));
    }

    public void removeExpiredItem(@NotNull AuctionHouseItem item) {
        this.expiredAuctionItems.remove(item);
    }

    @Unmodifiable
    public @NotNull Set<AuctionHouseItem> getExpiredAuctionItems() {
        this.expiredAuctionItems.removeIf(AuctionHouseItem::isExpired);
        return Set.copyOf(this.expiredAuctionItems);
    }

    public void clearExpiredItems() {
        this.expiredAuctionItems.clear();
    }

    public @Nullable Player getOnlinePlayer() {
        return Bukkit.getPlayer(this.playerId);
    }

    public @NotNull OfflinePlayer getOfflinePlayer() {
        return Bukkit.getOfflinePlayer(this.playerId);
    }

    /**
     * Returns the booster multiplier for the given type.
     * This method will also remove expired boosters from the player's booster set.
     *
     * @param type The type of booster to get the multiplier for.
     * @return The total multiplier for the specified booster type, including global and planet boosters.
     * If no boosters of the specified type are found, it returns 1.0 (no boost).
     */
    public float getBooster(final @NotNull BoosterType type) {
        final BoosterManager boosterManager = PRSkyblock.INSTANCE.getBoosterManager();

        if (boosterManager.removeExpiredBoosters(boosters))
            this.postRemoteChange();

        float globalMultiplier = boosterManager.getGlobalBooster(type);
        float planetMultiplier = boosterManager.getPlanetBooster(this.playerId, type);

        final float personalMultiplier = boosterManager.getMultiplier(type, boosters);
        return personalMultiplier + globalMultiplier + planetMultiplier + 1;
    }

    @UnmodifiableView
    public @NotNull Set<@NotNull ProtocolBooster> getBoosters() {
        return Collections.unmodifiableSet(this.boosters);
    }

    public boolean addBooster(@NotNull ProtocolBooster booster) {
        if (this.boosters.add(booster)) {
            this.postRemoteChange();
            return true;
        }
        return false;
    }

    public boolean removeBooster(@NotNull UUID boosterId) {
        if (this.boosters.removeIf(booster -> booster.getUuid().equals(boosterId))) {
            this.postRemoteChange();
            return true;
        }
        return false;
    }

    /**
     * Gets the player's home by name.
     *
     * @param homeName The name of the home to retrieve.
     * @return The PlayerHome object if found, null otherwise.
     */
    public @Nullable PlayerHome getHome(@NotNull String homeName) {
        return this.homes.stream()
                .filter(home -> home.getName().equalsIgnoreCase(homeName))
                .findFirst()
                .orElse(null);
    }

    /**
     * Adds a new home for the player.
     *
     * @param home The home to add.
     * @return true if the home was added successfully, false if a home with the same name already exists.
     */
    public boolean addHome(@NotNull PlayerHome home) {
        if (this.homes.stream()
                .anyMatch(existingHome -> existingHome.getName().equalsIgnoreCase(home.getName())))
            return false; // Home with the same name already exists

        return this.homes.add(home);
    }

    /**
     * Adds items to the lost items list with an expiration time based on the configured expiration duration.
     *
     * @param itemStacks The item stacks to add to the lost items list.
     * @implNote Should be run asynchronously to avoid blocking the main thread.
     * @see #addLostItems(LostItem...)
     */
    public void addLostItems(@NotNull Collection<@NotNull ItemStack> itemStacks) {
        this.addLostItems(itemStacks.stream()
                .map(itemStack -> new LostItem(
                        itemStack,
                        new Date(System.currentTimeMillis() + PlayerLostItemsConfig.ITEM_EXPIRY_MILLIS.get())
                ))
                .toArray(LostItem[]::new)
        );
    }

    /**
     * Adds items to the lost items list.
     * Entries are stored in a concurrent set that supports thread-safe additions.
     *
     * @param items The items to add to the lost items list.
     * @implNote Should be run asynchronously to avoid blocking the main thread.
     */
    public void addLostItems(@NotNull LostItem @NotNull ... items) {
        this.filterLostItems();

        Collections.addAll(lostItems, items);

        final Player player = this.getOnlinePlayer();
        final PlayerDeferredMessagesManager deferredMessagesManager = INSTANCE.getPlayerDeferredMessagesManager();

        for (final LostItem lostItem : items) {
            final ItemStack itemStack = lostItem.itemStack();

            if (player != null) {
                player.sendMessage(ColorUtils.color(
                        PRMessages.PLAYER_LOST_ITEMS_NOTIFY.get(),
                        Placeholder.component("item", ItemStackUtils.getDisplayName(itemStack)
                                .hoverEvent(itemStack)
                        ),
                        Placeholder.parsed("item_count", String.valueOf(itemStack.getAmount()))
                ));
                INSTANCE.getSounds().get("player-lost-items-notify").play(player);
            } else deferredMessagesManager.addValue(
                    playerId,
                    new DeferredMessage(
                            new ObjectId(),
                            playerId,
                            MiniMessage.miniMessage().serialize(ColorUtils.color(
                                    PRMessages.PLAYER_LOST_ITEMS_NOTIFY.get(),
                                    Placeholder.component("item", ItemStackUtils.getDisplayName(itemStack)
                                            .hoverEvent(itemStack)
                                    ),
                                    Placeholder.parsed("item_count", String.valueOf(itemStack.getAmount()))
                            )),
                            "player-lost-items-notify",
                            lostItem.expiresAt(),
                            "player-lost-item-notify",
                            Map.of()
                    ),
                    false
            );
        }

        if (player == null)
            deferredMessagesManager.saveAction();

        this.postRemoteChange();
    }

    /**
     * Removes expired items from the lost items list.
     * Expired entries can be removed safely from the concurrent set.
     *
     * @implNote Should be run asynchronously to avoid blocking the main thread.
     */
    public void filterLostItems() {
        lostItems.removeIf(LostItem::isExpired);
    }

    /**
     * Returns the player's name if available, otherwise returns "N/A".
     *
     * @return The player's name or "N/A" if the name is not set.
     */
    public @NotNull String getPlayerNameSafe() {
        return this.playerName != null ? this.playerName : "N/A";
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (!(obj instanceof PRPlayer that)) return false;
        return playerId.equals(that.playerId);
    }
}
