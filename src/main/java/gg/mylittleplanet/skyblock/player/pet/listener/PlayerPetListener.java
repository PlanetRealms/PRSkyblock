package gg.mylittleplanet.skyblock.player.pet.listener;

import gg.mylittleplanet.skyblock.annotation.MLPListener;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import gg.mylittleplanet.skyblock.player.event.MLPPlayerJoinEvent;
import gg.mylittleplanet.skyblock.player.pet.PlayerPet;
import gg.mylittleplanet.skyblock.player.pet.PlayerPetInstance;
import gg.mylittleplanet.toolkit.task.TaskScheduler;
import gg.mylittleplanet.toolkit.task.Tasks;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerQuitEvent;
import org.jetbrains.annotations.NotNull;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@MLPListener
public class PlayerPetListener implements Listener {
    private final TaskScheduler taskScheduler = INSTANCE.getTaskScheduler();
    private final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    private void onPlayerJoin(@NotNull MLPPlayerJoinEvent event) {
        final MLPPlayer player = event.getPlayer();
        final int petSlot = player.getSpawnedPetSlot();
        System.out.println("PET SLOT = " + petSlot);
        if (petSlot != -1) {
            final PlayerPet pet = player.getSlottedPets().get(petSlot);
            System.out.println("PET = " + pet);
            if (pet == null) {
                player.setSpawnedPetSlot(-1);
                return;
            }
            System.out.println("NEW INSTANCE");

            taskScheduler.schedule(Tasks.sync(INSTANCE, ctx ->
                    PlayerPetInstance.newInstance(player, pet, petSlot, false)
            ));
        }
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.HIGH)
    private void onPlayerQuit(@NotNull PlayerQuitEvent event) {
        final Player player = event.getPlayer();
        final MLPPlayer mlpPlayer = playerManager.getFromCache(player.getUniqueId());
        final PlayerPetInstance petInstance = mlpPlayer.getSpawnedPet();
        System.out.println("SPAWNED PET ON QUIT: " + petInstance);
        if (petInstance == null) return;

        System.out.println("REMOVED PET MOB");
        petInstance.removeMob();
    }
}
