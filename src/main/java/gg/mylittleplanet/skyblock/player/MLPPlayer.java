package gg.mylittleplanet.skyblock.player;

import dev.morphia.annotations.*;
import gg.mylittleplanet.skyblock.planet.data.PlanetData;
import gg.mylittleplanet.skyblock.planet.invite.PlanetInvite;
import lombok.*;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.*;

/**
 * Represents a player in the MLP Skyblock system.
 * This class is used to store player data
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
    @Reference
    private @NotNull List<@NotNull PlanetData> memberPlanets;
    private @NotNull List<@NotNull PlanetInvite> pendingInvites = new ArrayList<>();
    // FIXME finish this
    private int stars;

    public MLPPlayer(@NotNull UUID playerId) {
        this.playerId = playerId;
        this.playerName = null; // Player name will be set on join
        this.memberPlanets = new ArrayList<>();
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
