package com.planetrealms.skyblock.planet.data;

import com.planetrealms.protocol.logging.DebugSourceImpl;
import com.planetrealms.protocol.annotation.PRListener;
import com.planetrealms.protocol.location.LocationData;
import com.planetrealms.skyblock.planet.PlanetInstance;
import com.planetrealms.skyblock.planet.event.player.PlayerPlanetEnterEvent;
import com.planetrealms.skyblock.planet.event.player.PlayerPlanetLeaveEvent;
import com.planetrealms.skyblock.player.PRPlayer;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.jetbrains.annotations.NotNull;

import static com.planetrealms.skyblock.PRSkyblock.DEBUG_LOGGER;

@PRListener
public class PlanetDataListener implements Listener {

    @EventHandler(ignoreCancelled = true, priority = EventPriority.LOWEST)
    private void onPlanetEnter(PlayerPlanetEnterEvent event) {
        final Player bukkitPlayer = event.getPlayer().getOnlinePlayer();
        if (bukkitPlayer == null) return;

        // Presence is planet data, not a side effect of displaying the visitor action bar.
        // This also tracks arrivals from other worlds and other backend servers.
        event.getPlanetInstance().getPlanetData().addPlayerToWorld(bukkitPlayer);
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.LOWEST)
    private void onPlanetLeave(PlayerPlanetLeaveEvent event) {
        final PRPlayer player = event.getPlayer();
        final PlanetInstance planet = event.getPlanetInstance();
        final PlanetData planetData = planet.getPlanetData();

        final Player bukkitPlayer = player.getOnlinePlayer();
        if (bukkitPlayer == null) return;

        handlePlanetLeave(bukkitPlayer, planetData, event.getLastPlayerLocation());
    }

    public static void handlePlanetLeave(@NotNull Player bukkitPlayer, @NotNull PlanetData planetData, @NotNull LocationData lastLocation) {
        DEBUG_LOGGER.debug(
                DebugSourceImpl.PLANET_DATA,
                String.format(
                        "Saving player %s location on planet %s leave",
                        bukkitPlayer.getName(),
                        planetData.getPlanetId()
                )
        );
        
        final var playerId = bukkitPlayer.getUniqueId();
        planetData.removePlayerFromWorld(bukkitPlayer);
        // Save the player's location when they leave the planet
        planetData.savePlayerLocation(
                playerId,
                lastLocation
        );

        if (planetData.isMember(playerId, true))
            planetData.setLastMemberActivityTimestamp(System.currentTimeMillis());
    }
}
