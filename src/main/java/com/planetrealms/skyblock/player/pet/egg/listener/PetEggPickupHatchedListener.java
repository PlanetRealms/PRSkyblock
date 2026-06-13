package com.planetrealms.skyblock.player.pet.egg.listener;

import com.ticxo.modelengine.api.events.BaseEntityInteractEvent;
import com.planetrealms.commons.utils.ColorUtils;
import com.planetrealms.protocol.sound.PRSounds;
import com.planetrealms.protocol.annotation.PRListener;
import com.planetrealms.skyblock.config.PRMessages;
import com.planetrealms.skyblock.planet.PlanetInstance;
import com.planetrealms.skyblock.planet.PlanetManager;
import com.planetrealms.skyblock.planet.member.settings.PlanetMemberPermissionCheck;
import com.planetrealms.skyblock.planet.member.settings.PlanetMemberSettingImpl;
import com.planetrealms.skyblock.player.pet.egg.PetEggInstance;
import com.planetrealms.skyblock.player.pet.egg.gui.PetEggGUI;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@PRListener
public class PetEggPickupHatchedListener implements Listener {
    private final PlanetManager planetManager = INSTANCE.getPlanetManager();
    private final PRSounds sounds = INSTANCE.getSounds();

    @EventHandler(ignoreCancelled = true, priority = EventPriority.HIGH)
    private void onEggInteract(BaseEntityInteractEvent event) {
        final Player player = event.getPlayer();

        final World world = player.getWorld();
        final String worldName = world.getName();

        final PlanetInstance planetInstance = planetManager.getInstanceFromWorld(worldName);
        if (planetInstance == null) return;

        if (!planetManager.isPlanetWorldOfPlayer(player.getUniqueId(), worldName)) {
            player.sendMessage(ColorUtils.color(PRMessages.PLANET_NOT_YOUR_PLANET.get()));
            sounds.get("planet-not-your-planet").play(player);
            return;
        }

        final PetEggInstance petEggInstance = planetInstance.getSpawnedPetEggs().stream()
                .filter(eggInstance -> eggInstance.getActiveModel().equals(event.getModel()))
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
        )) return;

        new PetEggGUI(petEggInstance).show(player);
    }
}
