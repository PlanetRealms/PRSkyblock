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
import org.bukkit.event.block.BlockIgniteEvent;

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
    private void onSpread(BlockIgniteEvent event) {
        System.out.println("BLOCK IGNITE EVENT FIRED");
        final var cause = event.getCause();
        System.out.println("CAUSE = " + cause);
        if (cause != BlockIgniteEvent.IgniteCause.SPREAD
                && cause != BlockIgniteEvent.IgniteCause.LAVA
                && cause != BlockIgniteEvent.IgniteCause.LIGHTNING
                && cause != BlockIgniteEvent.IgniteCause.FIREBALL
        ) return;

        final Block block = event.getBlock();
        final World blockWorld = block.getWorld();
        final PlanetInstance planet = this.planetManager.getInstanceFromWorld(blockWorld.getName());
        if (planet == null) return;

        if (!planet.contains(block)
                || Objects.equals(planet.getPlanetData().getSettings().getSetting(PlanetSettingImpl.FIRE_SPREAD).getValue(), false)
        ) {
            System.out.println("IGNITE CANCELLED");
            event.setCancelled(true);
        }
    }
}
