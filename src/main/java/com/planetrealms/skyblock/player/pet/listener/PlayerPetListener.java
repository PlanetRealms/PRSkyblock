package com.planetrealms.skyblock.player.pet.listener;

import com.planetrealms.protocol.annotation.PRListener;
import com.planetrealms.protocol.sound.PRSounds;
import com.planetrealms.skyblock.player.PRPlayer;
import com.planetrealms.skyblock.player.PRPlayerManager;
import com.planetrealms.skyblock.player.event.PRPlayerJoinEvent;
import com.planetrealms.skyblock.player.event.PRPlayerQuitEvent;
import com.planetrealms.skyblock.player.pet.PlayerPet;
import com.planetrealms.skyblock.player.pet.PlayerPetFactory;
import com.planetrealms.skyblock.player.pet.PlayerPetInstance;
import com.planetrealms.skyblock.player.pet.gui.PlayerPetManageGUI;
import com.planetrealms.toolkit.task.TaskScheduler;
import com.planetrealms.toolkit.task.Tasks;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerInteractEvent;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@PRListener
public class PlayerPetListener implements Listener {
    private final TaskScheduler taskScheduler = INSTANCE.getTaskScheduler();
    private final PRPlayerManager playerManager = INSTANCE.getPlayerManager();
    private final PRSounds sounds = INSTANCE.getSounds();

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    private void onPlayerJoin(PRPlayerJoinEvent event) {
        final PRPlayer player = event.getPlayer();
        final int petSlot = player.getSpawnedPetSlot();
        if (petSlot != -1) {
            final PlayerPet pet = player.getSlottedPets().get(petSlot);
            if (pet == null) {
                player.setSpawnedPetSlot(-1);
                return;
            }

            PlayerPetInstance.newInstance(player, pet, petSlot, false);
        }
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.HIGH)
    private void onPlayerQuit(PRPlayerQuitEvent event) {
        final PRPlayer prPlayer = event.getPlayer();
        final PlayerPetInstance petInstance = prPlayer.getSpawnedPet();
        if (petInstance == null) return;

        taskScheduler.schedule(Tasks.sync(INSTANCE, ctx ->
                petInstance.removeMob()
        ));
    }

//    @EventHandler(priority = EventPriority.HIGHEST)
//    private void onPetInteract(BaseEntityInteractEvent event) {
//        final Player player = event.getPlayer();
//        final PRPlayer prPlayer = playerManager.getFromCache(player.getUniqueId());
//        final PlayerPetInstance spawnedPet = prPlayer.getSpawnedPet();
//        if (spawnedPet == null || !spawnedPet.getActiveModel().equals(event.getModel()))
//            return;
//
//        taskScheduler.schedule(Tasks.sync(INSTANCE, ctx ->
//                new PlayerPetManageGUI(prPlayer, spawnedPet).show(player)
//        ));
//        sounds.get("pet-manage-gui-open").play(player);
//    }

    @EventHandler(priority = EventPriority.LOWEST)
    private void onPetInteract(PlayerInteractEvent event) {
        if (!event.getAction().isRightClick()) return;
        final Player player = event.getPlayer();
        final PRPlayer prPlayer = playerManager.getFromCache(player.getUniqueId());
        final var item = event.getItem();
        if (item == null) return;
        final PlayerPet playerPet = PlayerPetFactory.fromItem(item);
        if (playerPet == null) return;

        new PlayerPetManageGUI(prPlayer, playerPet, player.getInventory().getHeldItemSlot()).show(player);
        sounds.get("pet-manage-gui-open").play(player);
    }
}
