package com.planetrealms.skyblock.player.pet.egg.listener;

import com.planetrealms.commons.utils.ColorUtils;
import com.planetrealms.protocol.sound.PRSounds;
import com.planetrealms.protocol.booster.BoosterType;
import com.planetrealms.skyblock.config.PRMessages;
import com.planetrealms.skyblock.planet.PlanetInstance;
import com.planetrealms.skyblock.planet.PlanetManager;
import com.planetrealms.skyblock.planet.member.settings.PlanetMemberPermissionCheck;
import com.planetrealms.skyblock.planet.member.settings.PlanetMemberSettingImpl;
import com.planetrealms.skyblock.player.PRPlayer;
import com.planetrealms.skyblock.player.pet.config.PetConfig;
import com.planetrealms.skyblock.player.pet.egg.PetEgg;
import com.planetrealms.skyblock.player.pet.egg.PetEggItemPDC;
import com.planetrealms.toolkit.utils.LocationDataParser;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.entity.Player;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.inventory.ItemStack;

import java.util.function.Consumer;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

public class PetEggPlaceHandler implements Consumer<BlockPlaceEvent> {

    @Override
    public void accept(BlockPlaceEvent event) {
        event.setCancelled(true);

        final String tierId = PetEggItemPDC.INSTANCE.getString(event.getItemInHand().getItemMeta());
        if (tierId == null || !PetConfig.Egg.TIERS.get().containsKey(tierId)) return;

        final Block block = event.getBlockPlaced();
        final Player player = event.getPlayer();

        final World world = player.getWorld();
        final String worldName = world.getName();

        final PlanetManager planetManager = INSTANCE.getPlanetManager();
        final PRSounds sounds = INSTANCE.getSounds();

        if (!planetManager.isPlanetWorldOfPlayer(player.getUniqueId(), worldName)) {
            player.sendMessage(ColorUtils.color(PRMessages.PLANET_PET_EGG_PLACE_ON_PLANET.get()));
            sounds.get("planet-pet-egg-place-on-planet").play(player);
            return;
        }

        // Check if the placement is valid
        if (!this.isValidPlacement(block)) {
            player.sendMessage(ColorUtils.color(PRMessages.PLANET_PET_EGG_INVALID_PLACEMENT.get()));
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
            player.sendMessage(ColorUtils.color(PRMessages.PLANET_EGG_ALREADY_PLACED_THERE.get()));
            sounds.get("planet-egg-already-placed-there").play(player);
            return;
        }

        final PRPlayer prPlayer = INSTANCE.getPlayerManager().getFromCache(player.getUniqueId());
        if (prPlayer == null) return;

        final float hatchSpeed = prPlayer.getBooster(BoosterType.PET_EGG_HATCH_SPEED);
        final long hatchTime = (long) Math.ceil(PetConfig.Egg.getTier(tierId).hatchTime() / hatchSpeed);

        final ItemStack itemStack = event.getItemInHand().clone();
        itemStack.setAmount(1);

        player.getInventory().removeItem(itemStack);

        planetInstance.addNewPetEgg(new PetEgg(
                LocationDataParser.fromBukkitLocation(eggLoc),
                System.currentTimeMillis() + hatchTime,
                tierId,
                hatchSpeed
        ));
    }

    private boolean isValidPlacement(Block block) {
        return block.getRelative(BlockFace.DOWN).getType().isSolid();
    }
}