package gg.mylittleplanet.skyblock.player.pet.egg.listener;

import gg.mylittleplanet.skyblock.annotation.MLPListener;
import gg.mylittleplanet.skyblock.config.MLPMessages;
import gg.mylittleplanet.skyblock.config.MLPSounds;
import gg.mylittleplanet.skyblock.planet.PlanetInstance;
import gg.mylittleplanet.skyblock.planet.PlanetManager;
import gg.mylittleplanet.skyblock.planet.event.player.PlayerPlanetBlockBreakEvent;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.pet.egg.PetEgg;
import gg.mylittleplanet.skyblock.player.pet.egg.PetEggInstance;
import gg.mylittleplanet.toolkit.mongo.type.LocationData;
import gg.mylittleplanet.toolkit.utils.ColorUtils;
import org.bukkit.Location;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockExplodeEvent;
import org.bukkit.event.entity.EntityExplodeEvent;

import java.util.Iterator;
import java.util.List;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@MLPListener
public class PetEggBreakBlockBelowListener implements Listener {
    private final PlanetManager planetManager = INSTANCE.getPlanetManager();
    private final MLPSounds sounds = INSTANCE.getSounds();

    @EventHandler(ignoreCancelled = true, priority = EventPriority.HIGH)
    private void onBlockBreak(PlayerPlanetBlockBreakEvent event) {
        final MLPPlayer mlpPlayer = event.getPlayer();
        final Player player = mlpPlayer.getOnlinePlayer();
        final Block block = event.getBlock();

        final PlanetInstance planetInstance = event.getPlanetInstance();
        if (isBlockBelowPetEgg(planetInstance, block)) {
            event.setCancelled(true);
            player.sendMessage(ColorUtils.color(MLPMessages.PLANET_PET_EGG_CANNOT_BREAK_BLOCK_BELOW.getValue()));
            sounds.get("planet-pet-egg-cannot-break-block-below").play(player);
        }
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.HIGH)
    private void onEntityExplode(EntityExplodeEvent event) {
        this.handleExplosion(event.blockList());
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.HIGH)
    private void onBlockExplode(BlockExplodeEvent event) {
        this.handleExplosion(event.blockList());
    }

    private void handleExplosion(List<Block> blockList) {
        // Get all planet instances where explosions might be happening

        final Iterator<Block> iterator = blockList.iterator();
        while (iterator.hasNext()) {
            final Block block = iterator.next();
            final PlanetInstance planetInstance = planetManager.getInstanceFromWorld(block.getWorld().getName());
            if (planetInstance == null || !this.isBlockBelowPetEgg(planetInstance, block)) continue;

            iterator.remove();
        }
    }

    private boolean isBlockBelowPetEgg(PlanetInstance planetInstance, Block block) {
        return planetInstance.getSpawnedPetEggs().stream()
                .map(PetEggInstance::getPetEgg)
                .map(PetEgg::locationData)
                .map(LocationData::toBukkitLocation)
                .map(Location::getBlock)
                .map(b -> b.getRelative(BlockFace.DOWN))
                .anyMatch(b -> b.equals(block));
    }
}