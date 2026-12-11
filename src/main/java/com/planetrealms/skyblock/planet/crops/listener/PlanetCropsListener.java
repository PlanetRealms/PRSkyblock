package com.planetrealms.skyblock.planet.crops.listener;

import com.planetrealms.protocol.annotation.PRListener;
import com.planetrealms.protocol.logging.DebugSourceImpl;
import com.planetrealms.skyblock.planet.PlanetInstance;
import com.planetrealms.skyblock.planet.PlanetManager;
import com.planetrealms.skyblock.planet.crops.CropType;
import com.planetrealms.skyblock.planet.crops.PlanetCropInstance;
import com.planetrealms.skyblock.planet.crops.event.PlanetCropBreakEvent;
import com.planetrealms.skyblock.planet.event.player.PlayerPlanetBlockBreakEvent;
import com.planetrealms.skyblock.planet.event.player.PlayerPlanetBlockPlaceEvent;
import com.planetrealms.skyblock.player.PRPlayer;
import com.planetrealms.toolkit.blocktracker.BlockTrackerAPI;
import com.planetrealms.toolkit.blocktracker.event.BlockChangeCause;
import com.planetrealms.toolkit.blocktracker.event.BlockChangeEvent;
import com.planetrealms.toolkit.blocktracker.event.BlockChangeType;
import com.planetrealms.toolkit.utils.CropUtils;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.jetbrains.annotations.NotNull;

import java.util.List;

import static com.planetrealms.skyblock.PRSkyblock.DEBUG_LOGGER;
import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@PRListener
public class PlanetCropsListener implements Listener {
    private final PlanetManager planetManager = INSTANCE.getPlanetManager();

    {
        BlockTrackerAPI.registerWorldBlockChangedCallback(this::onWorldBlockChanged);
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.HIGH)
    private void onPlanetBlockBreak(PlayerPlanetBlockBreakEvent event) {
        final Block block = event.getBlock();
        if (!CropUtils.isCrop(block.getType())) return;

        final PlanetInstance planetInstance = event.getPlanetInstance();

        final List<PlanetCropInstance> matchingCrops = planetInstance.getActiveCrops()
                .stream()
                .filter(planetCrop -> planetCrop.isPartOf(block))
                .toList();
        if (matchingCrops.isEmpty()) return;

        final PRPlayer prPlayer = event.getPlayer();

        for (final PlanetCropInstance cropInstance : matchingCrops) {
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
    }

    @EventHandler(ignoreCancelled = true)
    private void onPlanetBlockPlace(PlayerPlanetBlockPlaceEvent event) {
        final Material placedMaterial = event.getPlacedMaterial();
        if (CropType.fromMaterial(placedMaterial) == null) return;

        final Block block = event.getBlock();
        final PlanetInstance planetInstance = event.getPlanetInstance();
        if (event.getBlockAgainst().getType() == placedMaterial) return;

        DEBUG_LOGGER.debug(
                DebugSourceImpl.PLANET_CROPS,
                String.format(
                        "Player %s placed crop %s at planet %s (block=%s)",
                        event.getPlayer().getPlayerNameSafe(),
                        placedMaterial,
                        planetInstance.getPlanetId(),
                        block.getLocation().toVector()
                )
        );
        final PlanetCropInstance cropInstance = planetInstance.addNewCrop(block);
        if (cropInstance == null) return;

        cropInstance.setGrowthMultiplier(event.getPlayer().getAttributes().getCropTimeBonus().getValue().getFinalAmount());
    }

    private void onWorldBlockChanged(@NotNull BlockChangeEvent event) {
        if (event.getCause() == BlockChangeCause.PLAYER_BREAK || event.getCause() == BlockChangeCause.GROWTH) return;
        if (event.getChangeType() != BlockChangeType.REMOVED && event.getChangeType() != BlockChangeType.MOVED) return;

        final Block block = event.getBlock();
        if (!CropUtils.isCrop(block.getType())) return;

        final PlanetInstance planetInstance = this.planetManager.getInstanceFromWorld(block.getWorld().getName());
        if (planetInstance == null) return;

        final List<PlanetCropInstance> matchingCrops = planetInstance.getActiveCrops()
                .stream()
                .filter(planetCrop -> planetCrop.isPartOf(block))
                .toList();
        if (matchingCrops.isEmpty()) return;

        for (final PlanetCropInstance cropInstance : matchingCrops) {
            cropInstance.onBreak(block);

            DEBUG_LOGGER.debug(
                    DebugSourceImpl.PLANET_CROPS,
                    String.format(
                            "Non-player event (%s) removed crop block %s (%s) at planet %s (block=%s)",
                            event.getCause(),
                            block.getType(),
                            cropInstance.getPlanetCrop().getCropType(),
                            planetInstance.getPlanetId(),
                            block.getLocation().toVector()
                    )
            );

            if (!cropInstance.isValid())
                cropInstance.remove();
        }
    }
}
