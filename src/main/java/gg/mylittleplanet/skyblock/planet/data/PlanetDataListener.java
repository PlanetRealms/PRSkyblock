package gg.mylittleplanet.skyblock.planet.data;

import gg.mylittleplanet.skyblock.annotation.MLPListener;
import gg.mylittleplanet.skyblock.logger.DebugSource;
import gg.mylittleplanet.skyblock.planet.PlanetInstance;
import gg.mylittleplanet.skyblock.planet.event.player.PlayerPlanetLeaveEvent;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;

import static gg.mylittleplanet.skyblock.MLPSkyblock.DEBUG_LOGGER;
import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@MLPListener
public class PlanetDataListener implements Listener {

    @EventHandler(ignoreCancelled = true, priority = EventPriority.LOWEST)
    private void onPlanetLeave(PlayerPlanetLeaveEvent event) {
        final MLPPlayer player = event.getPlayer();
        final PlanetInstance planet = event.getPlanetInstance();
        final var playerId = player.getPlayerId();

        final PlanetData planetData = planet.getPlanetData();

        final Player bukkitPlayer = player.getOnlinePlayer();
        if (bukkitPlayer == null) return;

        planetData.removePlayerFromWorld(bukkitPlayer);

        // If the player has the metadata set, we do not save their location
        if (bukkitPlayer.hasMetadata("planet-saved-location-reset")) {
            bukkitPlayer.removeMetadata("planet-saved-location-reset", INSTANCE);
            planetData.getSavedPlayerLocations().remove(playerId);
            return;
        }

        DEBUG_LOGGER.debug(
                DebugSource.PLANET_DATA,
                String.format(
                        "Saving player %s location on planet %s leave",
                        event.getPlayer().getPlayerName(),
                        event.getPlanetInstance().getPlanetId()
                )
        );
        // Save the player's location when they leave the planet
        planetData.getSavedPlayerLocations().put(
                player.getPlayerId(),
                event.getLastPlayerLocation()
        );

        if (planetData.getMembersUUIDs(true).contains(player.getPlayerId()))
            planetData.setLastMemberActivityTimestamp(System.currentTimeMillis());
    }
}
