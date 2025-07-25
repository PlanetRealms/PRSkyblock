package gg.mylittleplanet.skyblock.planet;

import com.infernalsuite.asp.api.world.SlimeWorldInstance;
import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.skyblock.database.type.LocationData;
import gg.mylittleplanet.skyblock.planet.data.PlanetData;
import gg.mylittleplanet.skyblock.planet.data.PlanetHome;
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
    // is not the instance here because the instance can be invalided from the cache,
    // so we want to always get the planet data from the manager
    private final @NotNull UUID planetId;

    public @NotNull PlanetData getPlanetData() {
        return MLPSkyblock.INSTANCE.getPlanetDataManager().getOrThrow(
                planetId,
                () -> new IllegalStateException("Planet data not found for planet ID: " + planetId)
        );
    }

    /**
     * Returns the saved player location for the given player ID.
     * If no saved location is found, it returns the world's spawn location.
     *
     * @param playerId the UUID of the player
     * @return the saved player location, or the world's spawn location if not found
     */
    public @Nullable Location getSavedPlayerLocation(@NotNull UUID playerId) {
        final LocationData locationData = this.getPlanetData().getSavedPlayerLocations().get(playerId);
        return locationData != null
                ? locationData.toBukkitLocation()
                : null;
    }

    /**
     * Joins the player to the planet, teleporting them to their saved location
     * or the planet's home if no saved location exists.
     *
     * @param player the player to join the planet
     */
    public void joinPlayer(@NotNull Player player) {
        final UUID playerId = player.getUniqueId();
        final @Nullable Location savedLocation = this.getSavedPlayerLocation(playerId);

        player.teleportAsync(Objects.requireNonNullElseGet(
                savedLocation,
                () -> this.getPlanetData().getPlanetHome().location().toBukkitLocation()
        ));
        MLPSkyblock.INSTANCE.getSounds().get("planet-home").play(player);
    }

    /**
     * Warps the player to the planet's home location.
     *
     * @param player the player to warp
     */
    public void warpPlayer(@NotNull Player player) {
        final PlanetHome planetHome = this.getPlanetData().getPlanetHome();
        final @Nullable Location homeLoc = planetHome.location().toBukkitLocation();
        player.teleportAsync(homeLoc);
    }

    public @NotNull Set<@NotNull Player> getOnlineMembers(boolean includeOwner) {
        return this.getPlanetData().getOnlineMembers(includeOwner);
    }
}
