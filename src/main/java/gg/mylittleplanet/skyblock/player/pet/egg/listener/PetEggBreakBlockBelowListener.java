package gg.mylittleplanet.skyblock.player.pet.egg.listener;

import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.skyblock.annotation.MLPListener;
import gg.mylittleplanet.skyblock.config.MLPMessages;
import gg.mylittleplanet.skyblock.planet.PlanetInstance;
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

// FIXME need to check for explosions as well
@MLPListener
public class PetEggBreakBlockBelowListener implements Listener {

    @EventHandler(ignoreCancelled = true, priority = EventPriority.HIGH)
    private void onBlockBreak(PlayerPlanetBlockBreakEvent event) {
        final MLPPlayer mlpPlayer = event.getPlayer();
        final Player player = mlpPlayer.getOnlinePlayer();
        final Block block = event.getBlock();

        final PlanetInstance planetInstance = event.getPlanetInstance();
        final boolean blockUnderEgg = planetInstance.getSpawnedPetEggs().stream()
                .map(PetEggInstance::getPetEgg)
                .map(PetEgg::locationData)
                .map(LocationData::toBukkitLocation)
                .map(Location::getBlock)
                .map(b -> b.getRelative(BlockFace.DOWN))
                .anyMatch(b -> b.equals(block));

        if (!blockUnderEgg) return;

        event.setCancelled(true);

        player.sendMessage(ColorUtils.color(MLPMessages.PLANET_PET_EGG_CANNOT_BREAK_BLOCK_BELOW.getValue()));
        MLPSkyblock.INSTANCE.getSounds().get("planet-pet-egg-cannot-break-block-below").play(player);
    }
}
