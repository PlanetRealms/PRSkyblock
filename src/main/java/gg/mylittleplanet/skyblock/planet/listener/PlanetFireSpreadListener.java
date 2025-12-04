package gg.mylittleplanet.skyblock.planet.listener;

import gg.mylittleplanet.skyblock.annotation.MLPListener;
import gg.mylittleplanet.skyblock.planet.PlanetInstance;
import gg.mylittleplanet.skyblock.planet.PlanetManager;
import gg.mylittleplanet.skyblock.planet.settings.PlanetSettingImpl;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.event.Cancellable;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockIgniteEvent;
import org.bukkit.event.block.BlockSpreadEvent;

import java.util.Objects;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@MLPListener
public class PlanetFireSpreadListener implements Listener {

    private final PlanetManager planetManager = INSTANCE.getPlanetManager();

//    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
//    private void onSpread(BlockSpreadEvent event) {
//        final Block block = event.getBlock();
//        final World blockWorld = block.getWorld();
//        final PlanetInstance planet = this.planetManager.getInstanceFromWorld(blockWorld.getName());
//        if (planet == null) return;
//
//        if (!planet.contains(block)
//                || Objects.equals(planet.getPlanetData().getSettings().getSetting(PlanetSettingImpl.FIRE_SPREAD).getValue(), false)
//        )
//            event.setCancelled(true);
//    }

    // FIXME Finish this and make sure it works completely fine!
    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onSpread(BlockSpreadEvent event) {
        // this event also has the mushroom spread, so check if it's fire
        if (event.getNewState().getType() != Material.FIRE) return;

        final Block block = event.getBlock();
        this.checkFire(block, event);
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onIgnite(BlockIgniteEvent event) {
        // we probably want ignitions from flint and steel
        // FIXME maybe from other causes as well?
        if (event.getCause() == BlockIgniteEvent.IgniteCause.FLINT_AND_STEEL) return;

        final Block block = event.getBlock();
        this.checkFire(block, event);
    }

    private void checkFire(Block block, Cancellable cancellable) {
        final World blockWorld = block.getWorld();
        final PlanetInstance planet = this.planetManager.getInstanceFromWorld(blockWorld.getName());
        if (planet == null) return;

        if (!planet.contains(block)
                || Objects.equals(planet.getPlanetData().getSettings().getSetting(PlanetSettingImpl.FIRE_SPREAD).getValue(), false)
        )
            cancellable.setCancelled(true);
    }
}
