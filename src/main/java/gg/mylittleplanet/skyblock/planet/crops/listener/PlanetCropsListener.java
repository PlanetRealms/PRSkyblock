package gg.mylittleplanet.skyblock.planet.crops.listener;

import gg.mylittleplanet.skyblock.annotation.MLPListener;
import gg.mylittleplanet.skyblock.logger.DebugSource;
import gg.mylittleplanet.skyblock.planet.PlanetInstance;
import gg.mylittleplanet.skyblock.planet.crops.PlanetCropInstance;
import gg.mylittleplanet.skyblock.planet.crops.event.PlanetCropBreakEvent;
import gg.mylittleplanet.skyblock.planet.event.player.PlayerPlanetBlockBreakEvent;
import gg.mylittleplanet.skyblock.planet.event.player.PlayerPlanetBlockPlaceEvent;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.toolkit.utils.CropUtils;
import org.bukkit.block.Block;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;

import java.util.Optional;
import java.util.Set;

import static gg.mylittleplanet.skyblock.MLPSkyblock.DEBUG_LOGGER;

@MLPListener
public class PlanetCropsListener implements Listener {

    @EventHandler(ignoreCancelled = true, priority = EventPriority.HIGH)
    private void onPlanetBlockBreak(PlayerPlanetBlockBreakEvent event) {
        final Block block = event.getBlock();
        if (!CropUtils.isCrop(block.getType())) return;

        final PlanetInstance planetInstance = event.getPlanetInstance();

        final Optional<PlanetCropInstance> optional = Set.copyOf(planetInstance.getActiveCrops())
                .stream()
                .filter(planetCrop -> planetCrop.isPartOf(block))
                .findFirst();
        if (optional.isEmpty()) return;

        final MLPPlayer mlpPlayer = event.getPlayer();

        final PlanetCropInstance cropInstance = optional.get();
        cropInstance.onBreak(block);
        cropInstance.setGrowthMultiplier(mlpPlayer.getAttributes().getCropTimeBonus().getValue().getFinalAmount());

        DEBUG_LOGGER.debug(
                DebugSource.PLANET_CROPS,
                String.format(
                        "Player %s broke crop %s at planet %s (block=%s)",
                        mlpPlayer.getPlayerName(),
                        cropInstance.getPlanetCrop().getCropType(),
                        planetInstance.getPlanetId(),
                        block.getLocation().toVector()
                )
        );
        new PlanetCropBreakEvent(planetInstance, cropInstance, mlpPlayer).callEvent();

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
                DebugSource.PLANET_CROPS,
                String.format(
                        "Player %s placed crop %s at planet %s (block=%s)",
                        event.getPlayer().getPlayerName(),
                        block.getType(),
                        planetInstance.getPlanetId(),
                        block.getLocation().toVector()
                )
        );
        final PlanetCropInstance cropInstance = planetInstance.addNewCrop(block);
        cropInstance.setGrowthMultiplier(event.getPlayer().getAttributes().getCropTimeBonus().getValue().getFinalAmount());
    }
}
