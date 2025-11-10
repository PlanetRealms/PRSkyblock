package gg.mylittleplanet.skyblock.planet.data;

import gg.mylittleplanet.toolkit.mongo.type.LocationData;
import gg.mylittleplanet.skyblock.annotation.MLPListener;
import gg.mylittleplanet.skyblock.planet.PlanetInstance;
import gg.mylittleplanet.skyblock.planet.event.player.PlayerPlanetLeaveEvent;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@MLPListener
public class PlanetDataListener implements Listener {

    @EventHandler(ignoreCancelled = true, priority = EventPriority.LOWEST)
    private void onPlanetLeave(PlayerPlanetLeaveEvent event) {
        final MLPPlayer player = event.getPlayer();
        final PlanetInstance planet = event.getPlanetInstance();

        planet.getPlayersInWorld().remove(player.getPlayerId());

        final Player bukkitPlayer = player.getOnlinePlayer();
        if (bukkitPlayer == null) return;


        final PlanetData planetData = planet.getPlanetData();

        // If the player has the metadata set, we do not save their location
        if (bukkitPlayer.hasMetadata("planet-saved-location-reset")) {
            bukkitPlayer.removeMetadata("planet-saved-location-reset", INSTANCE);

            planetData.getSavedPlayerLocations().remove(player.getPlayerId());
            return;
        }

        // Save the player's location when they leave the planet
        planetData.getSavedPlayerLocations().put(
                player.getPlayerId(),
                LocationData.fromBukkitLocation(event.getLastPlayerLocation())
        );
    }
}
