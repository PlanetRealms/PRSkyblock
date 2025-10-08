package gg.mylittleplanet.skyblock.planet.listener;

import gg.mylittleplanet.skyblock.annotation.MLPListener;
import gg.mylittleplanet.skyblock.planet.PlanetInstance;
import gg.mylittleplanet.skyblock.planet.PlanetManager;
import gg.mylittleplanet.skyblock.planet.settings.PlanetSettingImpl;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockSpreadEvent;

import java.util.Objects;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

/**
 * Limits actions to within planet bounding boxes.
 */
@MLPListener
public class PlanetFireSpreadListener implements Listener {

    private final PlanetManager planetManager = INSTANCE.getPlanetManager();

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onSpread(BlockSpreadEvent event) {
        final Block block = event.getBlock();
        final World blockWorld = block.getWorld();
        final PlanetInstance planet = this.planetManager.getInstanceFromWorld(blockWorld.getName());
        if (planet == null) return;

        if (!planet.getRegionBox().contains(block.getX(), block.getY(), block.getZ())
                || Objects.equals(planet.getPlanetData().getSettings().getSetting(PlanetSettingImpl.FIRE_SPREAD).getValue(), true)
        )
            event.setCancelled(true);
    }
}
