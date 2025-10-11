package gg.mylittleplanet.skyblock.player.pet.listener;

import com.ticxo.modelengine.api.events.BaseEntityInteractEvent;
import gg.mylittleplanet.skyblock.annotation.MLPListener;
import gg.mylittleplanet.skyblock.config.MLPSounds;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import gg.mylittleplanet.skyblock.player.event.MLPPlayerJoinEvent;
import gg.mylittleplanet.skyblock.player.pet.PlayerPet;
import gg.mylittleplanet.skyblock.player.pet.PlayerPetInstance;
import gg.mylittleplanet.skyblock.player.pet.gui.PlayerPetManageGUI;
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
    private final MLPSounds sounds = INSTANCE.getSounds();

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    private void onPlayerJoin(@NotNull MLPPlayerJoinEvent event) {
        final MLPPlayer player = event.getPlayer();
        final int petSlot = player.getSpawnedPetSlot();
        if (petSlot != -1) {
            final PlayerPet pet = player.getSlottedPets().get(petSlot);
            if (pet == null) {
                player.setSpawnedPetSlot(-1);
                return;
            }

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
        if (petInstance == null) return;

        petInstance.removeMob();
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    private void onPetInteract(BaseEntityInteractEvent event) {
        final Player player = event.getPlayer();
        final MLPPlayer mlpPlayer = playerManager.getFromCache(player.getUniqueId());
        final PlayerPetInstance spawnedPet = mlpPlayer.getSpawnedPet();
        if (spawnedPet == null || !spawnedPet.getActiveModel().equals(event.getModel())) {
            System.out.println("NOT MATCHING");
            return;
        }

        taskScheduler.schedule(Tasks.sync(INSTANCE, ctx ->
                new PlayerPetManageGUI(mlpPlayer, spawnedPet.getPlayerPet()).show(player)
        ));
        sounds.get("pet-manage-gui-open").play(player);
    }
}
