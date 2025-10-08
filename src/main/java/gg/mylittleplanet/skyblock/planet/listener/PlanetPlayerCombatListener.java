package gg.mylittleplanet.skyblock.planet.listener;

import gg.mylittleplanet.skyblock.annotation.MLPListener;
import gg.mylittleplanet.skyblock.planet.PlanetInstance;
import gg.mylittleplanet.skyblock.planet.PlanetManager;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

/**
 * Limits actions to within planet bounding boxes.
 */
@MLPListener
public class PlanetPlayerCombatListener implements Listener {

    private final PlanetManager planetManager = INSTANCE.getPlanetManager();

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onSpread(EntityDamageByEntityEvent event) {
        if (!(event.getDamager() instanceof Player attacker)) return;
        if (!(event.getEntity() instanceof Player defender)) return;

        final World world = event.getDamageSource().getDamageLocation().getWorld();

        final PlanetInstance planet = this.planetManager.getInstanceFromWorld(world.getName());
        if (planet == null) return;

//        if (!Objects.equals(planet.getPlanetData().getSettings().getSetting(PlanetSettingImpl.PVP_GLOBAL).getValue(), true))
//            event.setCancelled(true);
    }
}
