package gg.mylittleplanet.skyblock.player.pet.egg.listener;

import gg.mylittleplanet.skyblock.config.MLPMessages;
import gg.mylittleplanet.skyblock.config.MLPSounds;
import gg.mylittleplanet.skyblock.planet.PlanetInstance;
import gg.mylittleplanet.skyblock.planet.PlanetManager;
import gg.mylittleplanet.skyblock.planet.member.settings.PlanetMemberPermissionCheck;
import gg.mylittleplanet.skyblock.planet.member.settings.PlanetMemberSettingImpl;
import gg.mylittleplanet.skyblock.player.pet.config.PetConfig;
import gg.mylittleplanet.skyblock.player.pet.egg.PetEgg;
import gg.mylittleplanet.toolkit.mongo.type.LocationData;
import gg.mylittleplanet.toolkit.utils.ColorUtils;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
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
        final MLPSounds sounds = INSTANCE.getSounds();

        if (!planetManager.isPlanetWorldOfPlayer(player.getUniqueId(), worldName)) {
            player.sendMessage(ColorUtils.color(MLPMessages.PLANET_PET_EGG_PLACE_ON_PLANET.getValue()));
            sounds.get("planet-pet-egg-place-on-planet").play(player);
            return;
        }

        // Check if the placement is valid
        if (!this.isValidPlacement(block)) {
            player.sendMessage(ColorUtils.color(MLPMessages.PLANET_PET_EGG_INVALID_PLACEMENT.getValue()));
            sounds.get("planet-pet-egg-invalid-placement").play(player);
            return;
        }

        final PlanetInstance planetInstance = planetManager.getInstanceFromWorld(worldName);

        if (!PlanetMemberPermissionCheck.passPermissionCheck(
                player,
                planetInstance.getPlanetData(),
                PlanetMemberSettingImpl.PLACE_AND_COLLECT_PET_EGGS
        )) {
            event.setCancelled(true);
            return;
        }

        // center of the block
        final Location eggLoc = new Location(
                world,
                block.getX() + 0.5,
                block.getY(),
                block.getZ() + 0.5
        );

        // check if egg is not already placed there
        if (planetInstance.getSpawnedPetEggs().stream()
                .anyMatch(eggInstance -> eggInstance.getLocation().equals(eggLoc))
        ) {
            player.sendMessage(ColorUtils.color(MLPMessages.PLANET_EGG_ALREADY_PLACED_THERE.getValue()));
            sounds.get("planet-egg-already-placed-there").play(player);
            return;
        }

        final ItemStack itemStack = event.getItemInHand().clone();
        itemStack.setAmount(1);

        player.getInventory().removeItem(itemStack);

        planetInstance.addNewPetEgg(new PetEgg(
                LocationData.fromBukkitLocation(eggLoc),
                System.currentTimeMillis() + PetConfig.Egg.HATCH_TIME.getValue()
        ));
    }

    private boolean isValidPlacement(Block block) {
        return block.getRelative(BlockFace.DOWN).getType().isSolid();
    }
}