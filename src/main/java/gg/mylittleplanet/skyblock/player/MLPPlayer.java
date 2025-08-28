package gg.mylittleplanet.skyblock.player;

import gg.mylittleplanet.morphia.annotations.Entity;
import gg.mylittleplanet.morphia.annotations.Id;
import gg.mylittleplanet.morphia.annotations.Indexed;
import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.skyblock.auction_house.AuctionHouseItem;
import gg.mylittleplanet.skyblock.booster.Booster;
import gg.mylittleplanet.skyblock.booster.BoosterManager;
import gg.mylittleplanet.skyblock.booster.BoosterType;
import gg.mylittleplanet.skyblock.economy.MLPEconomyType;
import gg.mylittleplanet.skyblock.leaderboard.LeaderboardEntry;
import gg.mylittleplanet.skyblock.leaderboard.impl.PlayerCurrencyLeaderboard;
import gg.mylittleplanet.skyblock.message_queue.RemoteEventBus;
import gg.mylittleplanet.skyblock.player.home.PlayerHome;
import gg.mylittleplanet.skyblock.player.remote.RemotePlayerData;
import gg.mylittleplanet.skyblock.player.remote.event.RemotePlayerDataModifyEvent;
import gg.mylittleplanet.skyblock.player.vault.PlayerVault;
import lombok.*;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.*;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

/**
 * Represents a player in the MLP Skyblock system.
 * This class is used to store player data in the database and manage player-related operations.
 */
@Entity(value = "players", useDiscriminator = false)
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class MLPPlayer {
    @Id
    private UUID playerId;
    // player name is always set again on each player join
    @Indexed
    private String playerName;
    // A set of planets this player is a member of
    private @Nullable UUID memberPlanet;
    private long money;
    private long exp;
    private long stars;
    private long firstLoginTimestamp;
    // is saved on player quit
    private long lastSeenTimestamp;
    private @NotNull ArrayList<@NotNull PlayerHome> homes;
    private @NotNull HashMap<@NotNull Integer, @NotNull PlayerVault> vaults;
    @Getter(value = AccessLevel.NONE)
    private @NotNull ArrayList<@NotNull AuctionHouseItem> expiredItems;
    private @NotNull ArrayList<@NotNull UUID> blockedPlayers;
    /**
     * Stores all the boosters for the player, excluding global ones. Note that this should not be used externally.
     */
    private @NotNull HashSet<@NotNull Booster> boosters;
    private transient boolean afk;

    public MLPPlayer(@NotNull UUID playerId) {
        this.playerId = playerId;
        this.playerName = null; // Player name will be set on join
        this.firstLoginTimestamp = System.currentTimeMillis();
        this.lastSeenTimestamp = System.currentTimeMillis();
        this.money = 0;
        this.exp = 0;
        this.stars = 0;
        this.homes = new ArrayList<>();
        this.expiredItems = new ArrayList<>();
        this.vaults = new HashMap<>();
        this.blockedPlayers = new ArrayList<>();
        this.boosters = new HashSet<>();
    }

    public void addExpiredItem(@NotNull AuctionHouseItem item) {
        if (this.expiredItems.contains(item)) return;

        this.expiredItems.add(item);
    }

    public void setMoney(long money) {
        this.updateLeaderboardCurrencyValue(MLPEconomyType.MONEY, money);
        this.money = money;
        this.postRemoteChange();
    }

    public void setStars(long stars) {
        this.updateLeaderboardCurrencyValue(MLPEconomyType.STARS, stars);
        this.stars = stars;
        this.postRemoteChange();
    }

    public void setExp(long exp) {
        this.updateLeaderboardCurrencyValue(MLPEconomyType.EXP, exp);
        this.exp = exp;
        this.postRemoteChange();
    }

    public void setMemberPlanet(@NotNull UUID planetId) {
        INSTANCE.getPlayerManager().setPlayerPlanetId(playerId, planetId);
        this.postRemoteChange();
    }

    public void removeMemberPlanet() {
        this.memberPlanet = null;
        INSTANCE.getPlayerManager().setPlayerPlanetId(playerId, playerId);
        this.postRemoteChange();
    }

    private void updateLeaderboardCurrencyValue(@NotNull MLPEconomyType economyType, long newValue) {
        INSTANCE.getLeaderboardManager().modifyEntry(
                PlayerCurrencyLeaderboard.getLeaderboardFromCurrency(economyType),
                LeaderboardEntry.forPlayerEconomy(this, economyType),
                newValue
        );
    }

    public void postRemoteChange() {
        // Notify the remote event bus about the update
        final RemoteEventBus remoteEventBus = MLPSkyblock.INSTANCE.getRemoteEventBus();
        remoteEventBus.post(new RemotePlayerDataModifyEvent(RemotePlayerData.of(this)));
    }

    public void removeExpiredItem(@NotNull AuctionHouseItem item) {
        this.expiredItems.remove(item);
    }

    public @NotNull List<AuctionHouseItem> getExpiredItems() {
        return new ArrayList<>(this.expiredItems);
    }

    public void clearExpiredItems() {
        this.expiredItems.clear();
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
        final BoosterManager boosterManager = MLPSkyblock.INSTANCE.getBoosterManager();

        boosterManager.removeExpiredBoosters(boosters);
        float globalMultiplier = boosterManager.getGlobalBooster(type);
        float planetMultiplier = boosterManager.getPlanetBooster(this.playerId, type);

        double multiplier = boosters.stream()
                .filter(booster -> booster.getType() == type)
                .mapToDouble(Booster::getMultiplier)
                .sum();
        return (float) multiplier + globalMultiplier + planetMultiplier + 1;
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

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (!(obj instanceof MLPPlayer that)) return false;
        return playerId.equals(that.playerId);
    }
}
