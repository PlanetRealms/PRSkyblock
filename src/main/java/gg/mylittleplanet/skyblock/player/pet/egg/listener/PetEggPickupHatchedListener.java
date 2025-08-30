package gg.mylittleplanet.skyblock.player.pet.egg.listener;

import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.skyblock.annotation.MLPListener;
import gg.mylittleplanet.skyblock.config.MLPMessages;
import gg.mylittleplanet.skyblock.planet.PlanetInstance;
import gg.mylittleplanet.skyblock.planet.PlanetManager;
import gg.mylittleplanet.skyblock.player.pet.egg.PetEggInstance;
import gg.mylittleplanet.toolkit.utils.ColorUtils;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerInteractAtEntityEvent;

@MLPListener
public class PetEggPickupHatchedListener implements Listener {
    private final PlanetManager planetManager = MLPSkyblock.INSTANCE.getPlanetManager();

    @EventHandler(ignoreCancelled = true, priority = EventPriority.HIGH)
    private void onEggInteract(PlayerInteractAtEntityEvent event) {
        final Player player = event.getPlayer();

        final World world = player.getWorld();
        final String worldName = world.getName();

        if (!planetManager.isPlanetWorldOfPlayer(player.getUniqueId(), worldName)) {
            player.sendMessage(ColorUtils.color(MLPMessages.PLANET_NOT_YOUR_PLANET.getValue()));
            MLPSkyblock.INSTANCE.getSounds().get("planet-not-your-planet").play(player);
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

        planetInstance.getSpawnedPetEggs().remove(petEggInstance);
        petEggInstance.remove();
        System.out.println("REMOVED EGG");

        // FIXME give the player the random pet item
    }
}
