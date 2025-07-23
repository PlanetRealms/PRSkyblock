package gg.mylittleplanet.skyblock.planet;

import com.infernalsuite.asp.api.world.SlimeWorldInstance;
import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.skyblock.database.type.LocationData;
import gg.mylittleplanet.skyblock.planet.data.PlanetData;
import gg.mylittleplanet.skyblock.planet.data.PlanetHome;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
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
        final LocationData locationData = this.planetData.getSavedPlayerLocations().get(playerId);
        return locationData != null
                ? locationData.toBukkitLocation()
                : null;
    }

    public boolean joinPlayer(@NotNull MLPPlayer mlpPlayer) {
        final UUID playerId = mlpPlayer.getPlayerId();
        final Player player = mlpPlayer.getOnlinePlayer();
        if (player == null) return false;

        final @Nullable Location savedLocation = this.getSavedPlayerLocation(playerId);
        System.out.println("SAVED LOCATION " + savedLocation);
        System.out.println("HOME LOCATION " + planetData.getPlanetHome().location());

        player.teleportAsync(Objects.requireNonNullElseGet(
                savedLocation,
                () -> planetData.getPlanetHome().location().toBukkitLocation()
        ));
        MLPSkyblock.INSTANCE.getSounds().get("planet-home").play(player);

        return true;
    }

    public boolean warpPlayer(@NotNull MLPPlayer mlpPlayer) {
        final Player player = mlpPlayer.getOnlinePlayer();
        if (player == null) return false;

        final PlanetHome planetHome = this.planetData.getPlanetHome();
        if (planetHome == null) return false;

        final @Nullable Location homeLoc = planetHome.location().toBukkitLocation();
        player.teleportAsync(homeLoc);

        return true;
    }

    public @NotNull Set<@NotNull Player> getOnlineMembers(boolean includeOwner) {
        return planetData.getOnlineMembers(includeOwner);
    }
}
