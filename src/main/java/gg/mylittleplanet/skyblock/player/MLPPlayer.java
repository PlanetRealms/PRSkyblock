package gg.mylittleplanet.skyblock.player;

import gg.mylittleplanet.morphia.annotations.Entity;
import gg.mylittleplanet.morphia.annotations.Id;
import gg.mylittleplanet.morphia.annotations.Indexed;
import lombok.*;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.*;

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
    private @NotNull List<@NotNull UUID> memberPlanets;
    private int stars;
    // FIXME actually update this when the player logs in
    //   maybe extend the all database players in cache with more data??
    private long firstLoginTimestamp;
    // FIXME actually update this when the player logs in
    //   maybe extend the all database players in cache with more data??
    // is saved on player quit
    private long lastSeenTimestamp;

    public MLPPlayer(@NotNull UUID playerId) {
        this.playerId = playerId;
        this.playerName = null; // Player name will be set on join
        this.memberPlanets = new ArrayList<>();
        this.firstLoginTimestamp = System.currentTimeMillis();
        this.lastSeenTimestamp = System.currentTimeMillis();
    }

    public @Nullable Player getOnlinePlayer() {
        return Bukkit.getPlayer(this.playerId);
    }

    public @NotNull OfflinePlayer getOfflinePlayer() {
        return Bukkit.getOfflinePlayer(this.playerId);
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (!(obj instanceof MLPPlayer that)) return false;
        return playerId.equals(that.playerId);
    }
}
