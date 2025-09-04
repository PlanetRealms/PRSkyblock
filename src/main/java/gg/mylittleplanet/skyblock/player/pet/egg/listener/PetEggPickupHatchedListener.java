package gg.mylittleplanet.skyblock.player.pet.egg.listener;

import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.skyblock.annotation.MLPListener;
import gg.mylittleplanet.skyblock.config.MLPMessages;
import gg.mylittleplanet.skyblock.config.MLPSounds;
import gg.mylittleplanet.skyblock.planet.PlanetInstance;
import gg.mylittleplanet.skyblock.planet.PlanetManager;
import gg.mylittleplanet.skyblock.planet.member.settings.PlanetMemberPermissionCheck;
import gg.mylittleplanet.skyblock.planet.member.settings.PlanetMemberSettingImpl;
import gg.mylittleplanet.skyblock.player.pet.egg.PetEggInstance;
import gg.mylittleplanet.skyblock.player.pet.egg.gui.PetEggGUI;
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
        if (petEggInstance == null) {
            System.out.println("NO EGG");
            return;
        }

        if (!PlanetMemberPermissionCheck.passPermissionCheck(
                player,
                planetInstance.getPlanetData(),
                PlanetMemberSettingImpl.PLACE_AND_COLLECT_PET_EGGS
        )) {
            event.setCancelled(true);
            return;
        }

        event.setCancelled(true);
        new PetEggGUI(petEggInstance).show(player);
    }
}
