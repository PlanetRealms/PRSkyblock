package gg.mylittleplanet.skyblock.player.pet.egg.listener;

import gg.mylittleplanet.skyblock.config.MLPMessages;
import gg.mylittleplanet.skyblock.planet.PlanetInstance;
import gg.mylittleplanet.skyblock.planet.PlanetManager;
import gg.mylittleplanet.skyblock.player.pet.config.PetConfig;
import gg.mylittleplanet.skyblock.player.pet.egg.PetEgg;
import gg.mylittleplanet.toolkit.mongo.type.LocationData;
import gg.mylittleplanet.toolkit.utils.ColorUtils;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.inventory.ItemStack;

import java.util.function.Consumer;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

public class PetEggPlaceHandler implements Consumer<BlockPlaceEvent> {

    @Override
    public void accept(BlockPlaceEvent event) {
        event.setCancelled(true);

        final Block block = event.getBlockPlaced();
        final Player player = event.getPlayer();

        final World world = player.getWorld();
        final String worldName = world.getName();

        final PlanetManager planetManager = INSTANCE.getPlanetManager();
        if (!planetManager.isPlanetWorldOfPlayer(player.getUniqueId(), worldName)) {
            player.sendMessage(ColorUtils.color(MLPMessages.PLANET_PET_EGG_PLACE_ON_PLANET.getValue()));
            INSTANCE.getSounds().get("planet-pet-egg-place-on-planet").play(player);
            return;
        }

        final PlanetInstance planetInstance = planetManager.getInstanceFromWorld(worldName);

        final ItemStack itemStack = event.getItemInHand().clone();
        itemStack.setAmount(1);

        player.getInventory().removeItem(itemStack);

        // FIXME add check for egg on the same location

        planetInstance.addNewPetEgg(new PetEgg(
                // center of the block
                LocationData.fromBukkitLocation(new Location(
                        world,
                        block.getX() + 0.5,
                        block.getY(),
                        block.getZ() + 0.5
                )),
                System.currentTimeMillis() + PetConfig.Egg.HATCH_TIME.getValue()
        ));
    }
}
