package com.planetrealms.skyblock.planet.listener;

import com.planetrealms.commons.utils.ColorUtils;
import com.planetrealms.protocol.annotation.PRListener;
import com.planetrealms.protocol.sound.PRSounds;
import com.planetrealms.skyblock.config.PRMessages;
import com.planetrealms.skyblock.planet.PlanetInstance;
import com.planetrealms.skyblock.planet.PlanetManager;
import com.planetrealms.skyblock.player.PRPlayerManager;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;

import java.util.UUID;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@PRListener
public class PlayerPlanetEntityCombatListener implements Listener {
    private final PlanetManager planetManager = INSTANCE.getPlanetManager();
    private final PRPlayerManager playerManager = INSTANCE.getPlayerManager();
    private final PRSounds sounds = INSTANCE.getSounds();

    @EventHandler(ignoreCancelled = true, priority = EventPriority.LOW)
    private void onMobHit(EntityDamageByEntityEvent event) {
        if (!(event.getDamager() instanceof Player player)) return;

        final UUID playerId = player.getUniqueId();
        final World playerWorld = player.getWorld();
        final PlanetInstance planet = planetManager.getInstanceFromWorld(playerWorld.getName());
        if (planet == null) return;

        if (!playerManager.getPlanetIdForPlayer(playerId).equals(planet.getPlanetId())) {
            player.sendMessage(ColorUtils.color(PRMessages.PLANET_NOT_YOUR_PLANET.get()));
            sounds.get("planet-not-your-planet").play(player);
            event.setCancelled(true);
        }
    }
}
