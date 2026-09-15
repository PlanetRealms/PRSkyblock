package com.planetrealms.skyblock.player.pet.egg.listener;

import com.planetrealms.commons.utils.ColorUtils;
import com.planetrealms.protocol.sound.PRSounds;
import com.planetrealms.protocol.annotation.PRListener;
import com.planetrealms.skyblock.config.PRMessages;
import com.planetrealms.skyblock.planet.PlanetInstance;
import com.planetrealms.skyblock.planet.PlanetManager;
import com.planetrealms.skyblock.planet.event.player.PlayerPlanetBlockBreakEvent;
import com.planetrealms.skyblock.player.PRPlayer;
import com.planetrealms.skyblock.player.pet.egg.PetEggInstance;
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

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@PRListener
public class PetEggBreakBlockBelowListener implements Listener {
    private final PlanetManager planetManager = INSTANCE.getPlanetManager();
    private final PRSounds sounds = INSTANCE.getSounds();

    @EventHandler(ignoreCancelled = true, priority = EventPriority.HIGH)
    private void onBlockBreak(PlayerPlanetBlockBreakEvent event) {
        final PRPlayer prPlayer = event.getPlayer();
        final Player player = prPlayer.getOnlinePlayer();
        final Block block = event.getBlock();

        final PlanetInstance planetInstance = event.getPlanetInstance();
        if (isBlockBelowPetEgg(planetInstance, block)) {
            event.setCancelled(true);
            player.sendMessage(ColorUtils.color(PRMessages.PLANET_PET_EGG_CANNOT_BREAK_BLOCK_BELOW.get()));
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
                .map(PetEggInstance::getLocation)
                .map(Location::getBlock)
                .map(b -> b.getRelative(BlockFace.DOWN))
                .anyMatch(b -> b.equals(block));
    }
}