package gg.mylittleplanet.skyblock.player.listener;

import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.skyblock.ability.impl.crop_trampling.CropTramplingAbilityExecutionContext;
import gg.mylittleplanet.protocol.annotation.MLPListener;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import gg.mylittleplanet.skyblock.player.pet.PlayerPetInstance;
import gg.mylittleplanet.skyblock.player.pet.ability.PetAbilities;
import gg.mylittleplanet.skyblock.player.pet.ability.PetAbilityExecution;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;

@MLPListener
public class PlayerCropTramplingListener implements Listener {
    private final MLPPlayerManager playerManager = MLPSkyblock.INSTANCE.getPlayerManager();

    @EventHandler(ignoreCancelled = true, priority = EventPriority.HIGH)
    private void onDamage(PlayerInteractEvent event) {
        final Player player = event.getPlayer();
        if (!event.hasBlock() || event.getClickedBlock().getType() != Material.FARMLAND || event.getAction() != Action.PHYSICAL)
            return;

        final MLPPlayer mlpPlayer = this.playerManager.getFromCache(player.getUniqueId());
        final PlayerPetInstance petInstance = mlpPlayer.getSpawnedPet();

        if (petInstance != null) {
            final var context = new CropTramplingAbilityExecutionContext(event);
            final var execution = new PetAbilityExecution(context, petInstance);

            // ability was executed and event cancelled
            if (!PetAbilities.REGISTRY.CROP_TRAMPLING.handle(execution).isEmpty()) return;
        }
    }
}
