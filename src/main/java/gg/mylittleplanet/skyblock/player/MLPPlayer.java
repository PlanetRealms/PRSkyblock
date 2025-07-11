package gg.mylittleplanet.skyblock.player;

import dev.morphia.annotations.Entity;
import dev.morphia.annotations.Id;
import dev.morphia.annotations.Reference;
import gg.mylittleplanet.skyblock.planet.data.PlanetData;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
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
@Entity("players")
@Getter
@Setter
@AllArgsConstructor
public class MLPPlayer {
    @Id
    private final @NotNull UUID playerId;
    // FIXME always set the name on player join
    private @NotNull String playerName;
    // A set of planets this player is a member of
    @Reference
    private @NotNull List<@NotNull PlanetData> memberPlanets;

    public MLPPlayer(@NotNull UUID playerId) {
        this.playerId = playerId;
        this.playerName = "";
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
