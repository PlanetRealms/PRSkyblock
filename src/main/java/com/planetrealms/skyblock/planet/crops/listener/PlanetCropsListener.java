package com.planetrealms.skyblock.planet.crops.listener;

import com.planetrealms.protocol.logging.DebugSourceImpl;
import com.planetrealms.protocol.annotation.PRListener;
import com.planetrealms.skyblock.planet.PlanetInstance;
import com.planetrealms.skyblock.planet.crops.PlanetCropInstance;
import com.planetrealms.skyblock.planet.crops.event.PlanetCropBreakEvent;
import com.planetrealms.skyblock.planet.event.player.PlayerPlanetBlockBreakEvent;
import com.planetrealms.skyblock.planet.event.player.PlayerPlanetBlockPlaceEvent;
import com.planetrealms.skyblock.player.PRPlayer;
import com.planetrealms.toolkit.utils.CropUtils;
import org.bukkit.block.Block;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;

import java.util.Optional;

import static com.planetrealms.skyblock.PRSkyblock.DEBUG_LOGGER;

@PRListener
public class PlanetCropsListener implements Listener {

    @EventHandler(ignoreCancelled = true, priority = EventPriority.HIGH)
    private void onPlanetBlockBreak(PlayerPlanetBlockBreakEvent event) {
        final Block block = event.getBlock();
        if (!CropUtils.isCrop(block.getType())) return;

        final PlanetInstance planetInstance = event.getPlanetInstance();

        final Optional<PlanetCropInstance> optional = planetInstance.getActiveCrops()
                .stream()
                .filter(planetCrop -> planetCrop.isPartOf(block))
                .findFirst();
        if (optional.isEmpty()) return;

        final PRPlayer prPlayer = event.getPlayer();

        final PlanetCropInstance cropInstance = optional.get();
        cropInstance.onBreak(block);
        cropInstance.setGrowthMultiplier(prPlayer.getAttributes().getCropTimeBonus().getValue().getFinalAmount());

        DEBUG_LOGGER.debug(
                DebugSourceImpl.PLANET_CROPS,
                String.format(
                        "Player %s broke crop %s at planet %s (block=%s)",
                        prPlayer.getPlayerNameSafe(),
                        cropInstance.getPlanetCrop().getCropType(),
                        planetInstance.getPlanetId(),
                        block.getLocation().toVector()
                )
        );
        new PlanetCropBreakEvent(planetInstance, cropInstance, prPlayer).callEvent();

        if (!cropInstance.isValid())
            cropInstance.remove();
    }

    @EventHandler(ignoreCancelled = true)
    private void onPlanetBlockPlace(PlayerPlanetBlockPlaceEvent event) {
        final Block block = event.getBlock();
        if (!CropUtils.isCrop(block.getType())) return;

        final PlanetInstance planetInstance = event.getPlanetInstance();
        if (event.getBlockAgainst().getType() == block.getType()) return;

        DEBUG_LOGGER.debug(
                DebugSourceImpl.PLANET_CROPS,
                String.format(
                        "Player %s placed crop %s at planet %s (block=%s)",
                        event.getPlayer().getPlayerNameSafe(),
                        block.getType(),
                        planetInstance.getPlanetId(),
                        block.getLocation().toVector()
                )
        );
        final PlanetCropInstance cropInstance = planetInstance.addNewCrop(block);
        cropInstance.setGrowthMultiplier(event.getPlayer().getAttributes().getCropTimeBonus().getValue().getFinalAmount());
    }
}
