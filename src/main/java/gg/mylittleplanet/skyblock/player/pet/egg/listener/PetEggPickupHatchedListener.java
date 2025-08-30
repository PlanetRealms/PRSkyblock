package gg.mylittleplanet.skyblock.player.pet.egg.listener;

import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.skyblock.annotation.MLPListener;
import gg.mylittleplanet.skyblock.config.MLPMessages;
import gg.mylittleplanet.skyblock.config.MLPSounds;
import gg.mylittleplanet.skyblock.planet.PlanetInstance;
import gg.mylittleplanet.skyblock.planet.PlanetManager;
import gg.mylittleplanet.skyblock.player.pet.PlayerPet;
import gg.mylittleplanet.skyblock.player.pet.egg.PetEggInstance;
import gg.mylittleplanet.toolkit.utils.ColorUtils;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerInteractAtEntityEvent;
import org.bukkit.inventory.ItemStack;

@MLPListener
public class PetEggPickupHatchedListener implements Listener {
    private final PlanetManager planetManager = MLPSkyblock.INSTANCE.getPlanetManager();
    private final MLPSounds sounds = MLPSkyblock.INSTANCE.getSounds();

    @EventHandler(ignoreCancelled = true, priority = EventPriority.HIGH)
    private void onEggInteract(PlayerInteractAtEntityEvent event) {
        final Player player = event.getPlayer();

        final World world = player.getWorld();
        final String worldName = world.getName();

        if (!planetManager.isPlanetWorldOfPlayer(player.getUniqueId(), worldName)) {
            player.sendMessage(ColorUtils.color(MLPMessages.PLANET_NOT_YOUR_PLANET.getValue()));
            sounds.get("planet-not-your-planet").play(player);
            return;
        }

        final PlanetInstance planetInstance = planetManager.getInstanceFromWorld(worldName);
        final PetEggInstance petEggInstance = planetInstance.getSpawnedPetEggs().stream()
                .filter(eggInstance -> eggInstance.getMob().equals(event.getRightClicked()))
                .findFirst()
                .orElse(null);
        if (petEggInstance == null || !petEggInstance.isHatched()) {
            System.out.println("NO EGG = " + (petEggInstance == null));
            System.out.println("NOT HATCHED = " + (petEggInstance != null && !petEggInstance.isHatched()));
            return;
        }

        final PlayerPet playerPet = PlayerPet.getRandomPet();

        final ItemStack petItem = playerPet.getTypeConfig().item().build();
        if (!player.getInventory().addItem(petItem).isEmpty()) {
            player.sendMessage(ColorUtils.color(MLPMessages.PLANET_PET_EGG_PICKUP_INVENTORY_FULL.getValue()));
            sounds.get("planet-pet-egg-pickup-inventory-full").play(player);
            return;
        }

        planetInstance.getSpawnedPetEggs().remove(petEggInstance);
        petEggInstance.remove();

        // FIXME add the GUI to confirm and to re-place the egg wherever and reset the countdown
        System.out.println("REMOVED EGG");

        player.sendMessage(ColorUtils.color(
                MLPMessages.PLANET_PET_EGG_PICKUP_SUCCESS.getValue(),
                Placeholder.component("pet_display", ColorUtils.color(playerPet.getTypeConfig().display()))
        ));
        sounds.get("planet-pet-egg-pickup-success").play(player);
    }
}
