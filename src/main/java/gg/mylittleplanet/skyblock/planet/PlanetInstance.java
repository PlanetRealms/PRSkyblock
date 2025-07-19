package gg.mylittleplanet.skyblock.planet;

import com.infernalsuite.asp.api.world.SlimeWorldInstance;
import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.skyblock.config.MLPMessages;
import gg.mylittleplanet.skyblock.config.MLPSounds;
import gg.mylittleplanet.skyblock.planet.data.PlanetData;
import gg.mylittleplanet.skyblock.planet.data.PlanetWarp;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.toolkit.utils.ColorUtils;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Objects;
import java.util.Set;
import java.util.UUID;

/**
 * Represents a running instance of a planet.
 */
@RequiredArgsConstructor
@Getter
public class PlanetInstance {
    private final @NotNull SlimeWorldInstance worldInstance;
    private final @NotNull PlanetData planetData;

    /**
     * Returns the saved player location for the given player ID.
     * If no saved location is found, it returns the world's spawn location.
     *
     * @param playerId the UUID of the player
     * @return the saved player location, or the world's spawn location if not found
     */
    public @Nullable Location getSavedPlayerLocation(@NotNull UUID playerId) {
        return this.planetData.getSavedPlayerLocations().get(playerId);
    }

    public boolean joinPlayer(@NotNull MLPPlayer mlpPlayer) {
        final UUID playerId = mlpPlayer.getPlayerId();
        final Player player = mlpPlayer.getOnlinePlayer();
        if (player == null) return false;

        final @Nullable Location savedLocation = this.getSavedPlayerLocation(playerId);

        player.teleportAsync(Objects.requireNonNullElseGet(
                savedLocation,
                () -> this.worldInstance.getBukkitWorld().getSpawnLocation()
        ));
        MLPSkyblock.INSTANCE.getSounds().get("planet-home").play(player);

        return true;
    }

    public boolean warpPlayer(@NotNull MLPPlayer mlpPlayer) {
        final Player player = mlpPlayer.getOnlinePlayer();
        if (player == null) return false;

        final PlanetWarp planetWarp = this.planetData.getPlanetWarp();
        if (planetWarp == null) return false;

        final @Nullable Location warpLoc = planetWarp.location();
        player.teleportAsync(warpLoc);

        final MLPSounds sounds = MLPSkyblock.INSTANCE.getSounds();

        // notify local players about the warp usage
        // remote players will be notified by the remote event bus and the listener
        this.getOnlineMembers(true).stream()
                .filter(onlineMember -> !onlineMember.getUniqueId().equals(player.getUniqueId()))
                .forEach(onlineMember -> {
                    onlineMember.sendMessage(ColorUtils.color(
                            MLPMessages.PLANET_WARP_USED.getValue(),
                            Placeholder.parsed("player", player.getName())
                    ));
                    sounds.get("planet-warp-used").play(onlineMember);
                });

       sounds.get("planet-warp").play(player);
        return true;
    }

    public @NotNull Set<@NotNull Player> getOnlineMembers(boolean includeOwner) {
        return planetData.getOnlineMembers(includeOwner);
    }
}
