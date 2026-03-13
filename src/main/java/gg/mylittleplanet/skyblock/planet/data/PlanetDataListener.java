package gg.mylittleplanet.skyblock.planet.data;

import gg.mylittleplanet.protocol.DebugSourceImpl;
import gg.mylittleplanet.protocol.annotation.MLPListener;
import gg.mylittleplanet.protocol.location.LocationData;
import gg.mylittleplanet.skyblock.planet.PlanetInstance;
import gg.mylittleplanet.skyblock.planet.PlanetManager;
import gg.mylittleplanet.skyblock.planet.event.player.PlayerPlanetLeaveEvent;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.jetbrains.annotations.NotNull;

import static gg.mylittleplanet.skyblock.MLPSkyblock.DEBUG_LOGGER;
import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@MLPListener
public class PlanetDataListener implements Listener {
    private static final PlanetManager PLANET_MANAGER = INSTANCE.getPlanetManager();

    @EventHandler(ignoreCancelled = true, priority = EventPriority.LOWEST)
    private void onPlanetLeave(PlayerPlanetLeaveEvent event) {
        final MLPPlayer player = event.getPlayer();
        final PlanetInstance planet = event.getPlanetInstance();
        final PlanetData planetData = planet.getPlanetData();

        final Player bukkitPlayer = player.getOnlinePlayer();
        if (bukkitPlayer == null) return;

        handlePlanetLeave(bukkitPlayer, planetData, event.getLastPlayerLocation());
    }

    public static void handlePlanetLeave(@NotNull Player bukkitPlayer, @NotNull PlanetData planetData, @NotNull LocationData lastLocation) {
        final var playerId = bukkitPlayer.getUniqueId();
        planetData.removePlayerFromWorld(bukkitPlayer);

        // If the player has the metadata set, we do not save their location
        if (bukkitPlayer.hasMetadata("planet-saved-location-reset")) {
            bukkitPlayer.removeMetadata("planet-saved-location-reset", INSTANCE);
            planetData.removeSavedPlayerLocation(playerId);
            return;
        }

        DEBUG_LOGGER.debug(
                DebugSourceImpl.PLANET_DATA,
                String.format(
                        "Saving player %s location on planet %s leave",
                        bukkitPlayer.getName(),
                        planetData.getPlanetId()
                )
        );
        // Save the player's location when they leave the planet
        planetData.savePlayerLocation(
                playerId,
                lastLocation
        );

        if (planetData.getMembersUUIDs(true).contains(playerId))
            planetData.setLastMemberActivityTimestamp(System.currentTimeMillis());
    }
}
