package gg.mylittleplanet.skyblock.planet.listener;

import gg.mylittleplanet.commons.utils.ColorUtils;
import gg.mylittleplanet.protocol.annotation.MLPListener;
import gg.mylittleplanet.protocol.sound.MLPSounds;
import gg.mylittleplanet.skyblock.config.MLPMessages;
import gg.mylittleplanet.skyblock.planet.PlanetInstance;
import gg.mylittleplanet.skyblock.planet.PlanetManager;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;

import java.util.UUID;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@MLPListener
public class PlayerPlanetEntityCombatListener implements Listener {
    private final PlanetManager planetManager = INSTANCE.getPlanetManager();
    private final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();
    private final MLPSounds sounds = INSTANCE.getSounds();

    @EventHandler(ignoreCancelled = true, priority = EventPriority.LOW)
    private void onMobHit(EntityDamageByEntityEvent event) {
        if (!(event.getDamager() instanceof Player player)) return;

        final UUID playerId = player.getUniqueId();
        final World playerWorld = player.getWorld();
        final PlanetInstance planet = planetManager.getInstanceFromWorld(playerWorld.getName());
        if (planet == null) return;

        if (!playerManager.getPlanetIdForPlayer(playerId).equals(planet.getPlanetId())) {
            player.sendMessage(ColorUtils.color(MLPMessages.PLANET_NOT_YOUR_PLANET.get()));
            sounds.get("planet-not-your-planet").play(player);
            event.setCancelled(true);
        }
    }
}
