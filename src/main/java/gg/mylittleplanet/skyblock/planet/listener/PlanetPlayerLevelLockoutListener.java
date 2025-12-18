package gg.mylittleplanet.skyblock.planet.listener;

import gg.mylittleplanet.skyblock.annotation.MLPListener;
import gg.mylittleplanet.skyblock.planet.PlanetInstance;
import gg.mylittleplanet.skyblock.planet.PlanetManager;
import gg.mylittleplanet.skyblock.planet.config.level.PlanetLevelConfig;
import gg.mylittleplanet.skyblock.planet.data.PlanetData;
import gg.mylittleplanet.skyblock.planet.upgrade.PlanetUpgrade;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerInteractEvent;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@MLPListener
public class PlanetPlayerLevelLockoutListener implements Listener {
    private final PlanetManager planetManager = INSTANCE.getPlanetManager();

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onInteract(PlayerInteractEvent event) {
        final Player player = event.getPlayer();
        final World world = player.getWorld();

        final PlanetInstance planet = this.planetManager.getInstanceFromWorld(world.getName());
        if (planet == null) return;

        final PlanetData planetData = planet.getPlanetData();
        final PlanetLevelConfig levelConfig = planetData.getPlanetConfig().levelConfig();

        final int planetLevel = planetData.getUpgrades().getUpgradeLevel(PlanetUpgrade.LEVEL);

        final Material type = event.getMaterial();
        if (levelConfig.getRequiredLevel(type) <= planetLevel) return;

        event.setCancelled(true);
    }
}
