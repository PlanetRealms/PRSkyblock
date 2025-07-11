package gg.mylittleplanet.skyblock.planet;

import com.infernalsuite.asp.api.world.SlimeWorldInstance;
import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.skyblock.planet.data.PlanetData;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Represents a running instance of a planet.
 */
@RequiredArgsConstructor
@Getter
public class PlanetInstance {
    private final @NotNull SlimeWorldInstance worldInstance;
    private final @NotNull PlanetData planetData;

    public @NotNull Location getSavedPlayerLocation(@NotNull UUID playerId) {
        return this.planetData.getSavedPlayerLocations().getOrDefault(playerId, this.worldInstance.getBukkitWorld().getSpawnLocation());
    }

    public boolean joinPlayer(@NotNull MLPPlayer mlpPlayer) {
        final UUID playerId = mlpPlayer.getPlayerId();
        final Player player = mlpPlayer.getOnlinePlayer();
        System.out.println("OFFLINE PLAYER? " + (player == null));
        if (player == null) return false;

        player.teleportAsync(this.getSavedPlayerLocation(playerId));
        MLPSkyblock.INSTANCE.getSounds().get("planet-home").play(player);
        System.out.println("JOINED WTF");

        return true;
    }

    public @NotNull List<@NotNull Player> getOnlineMembers(boolean includeOwner) {
        final List<Player> onlineMembers = new ArrayList<>();
        for (UUID memberId : this.planetData.getMembers()) {
            final Player onlinePlayer = Bukkit.getPlayer(memberId);
            if (onlinePlayer == null) continue;

            onlineMembers.add(onlinePlayer);
        }
        if (includeOwner) {
            final Player owner = Bukkit.getPlayer(this.planetData.getPlanetId());
            if (owner != null && !onlineMembers.contains(owner))
                onlineMembers.add(owner);
        }
        return onlineMembers;
    }
}
