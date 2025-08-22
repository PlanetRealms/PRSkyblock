package gg.mylittleplanet.skyblock.planet.crops.listener;

import gg.mylittleplanet.skyblock.annotation.MLPListener;
import gg.mylittleplanet.skyblock.planet.PlanetInstance;
import gg.mylittleplanet.skyblock.planet.crops.CropUtils;
import gg.mylittleplanet.skyblock.planet.event.player.PlayerPlanetBlockBreakEvent;
import gg.mylittleplanet.skyblock.planet.event.player.PlayerPlanetBlockPlaceEvent;
import gg.mylittleplanet.toolkit.mongo.type.LocationData;
import org.bukkit.block.Block;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;

@MLPListener
public class PlanetCropsListener implements Listener {

    @EventHandler(ignoreCancelled = true)
    private void onPlanetBlockBreak(PlayerPlanetBlockBreakEvent event) {
        final Block block = event.getBlock();
        if (!CropUtils.isCrop(block.getType())) return;

        final PlanetInstance planetInstance = event.getPlanetInstance();

        // FIXME not 100% sure whether this will equal the same location as stored
        planetInstance.getPlanetData().getCrops().remove(LocationData.fromBukkitLocation(block.getLocation()));
    }

    @EventHandler(ignoreCancelled = true)
    private void onPlanetBlockPlace(PlayerPlanetBlockPlaceEvent event) {
        final Block block = event.getBlock();
        if (!CropUtils.isCrop(block.getType())) return;

        final PlanetInstance planetInstance = event.getPlanetInstance();

        planetInstance.getPlanetData().getCrops().add(LocationData.fromBukkitLocation(block.getLocation()));
    }
}
