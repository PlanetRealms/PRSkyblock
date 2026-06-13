package com.planetrealms.skyblock.planet.listener;

import com.planetrealms.commons.utils.ColorUtils;
import com.planetrealms.protocol.sound.PRSounds;
import com.planetrealms.protocol.annotation.PRListener;
import com.planetrealms.skyblock.config.PRMessages;
import com.planetrealms.skyblock.planet.PlanetInstance;
import com.planetrealms.skyblock.planet.PlanetManager;
import com.planetrealms.skyblock.player.PRPlayerManager;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerInteractEvent;

import java.util.UUID;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@PRListener
public class PlayerPlanetInteractListener implements Listener {
    private final PlanetManager planetManager = INSTANCE.getPlanetManager();
    private final PRPlayerManager playerManager = INSTANCE.getPlayerManager();
    private final PRSounds sounds = INSTANCE.getSounds();
    
    @EventHandler(priority = EventPriority.LOW, ignoreCancelled = true)
    private void onInteract(PlayerInteractEvent event) {
        
        final Player player = event.getPlayer();
        final UUID playerId = player.getUniqueId();

        final World playerWorld = player.getWorld();
        final PlanetInstance planet = planetManager.getInstanceFromWorld(playerWorld.getName());
        if (planet == null) return;

        if (!playerManager.getPlanetIdForPlayer(playerId).equals(planet.getPlanetId())) {
            player.sendMessage(ColorUtils.color(PRMessages.PLANET_NOT_YOUR_PLANET.get()));
            sounds.get("planet-not-your-planet").play(player);
            event.setCancelled(true);
            return;
        }

        final Location loc = event.getInteractionPoint();
        if (loc == null) return;

        if (!planet.contains(loc.toVector(), true))
            event.setCancelled(true);
    }
}
