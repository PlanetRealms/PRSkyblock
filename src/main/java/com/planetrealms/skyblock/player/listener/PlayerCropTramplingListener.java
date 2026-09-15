package com.planetrealms.skyblock.player.listener;

import com.planetrealms.skyblock.PRSkyblock;
import com.planetrealms.skyblock.ability.impl.crop_trampling.CropTramplingAbilityExecutionContext;
import com.planetrealms.protocol.annotation.PRListener;
import com.planetrealms.skyblock.player.PRPlayer;
import com.planetrealms.skyblock.player.PRPlayerManager;
import com.planetrealms.skyblock.player.pet.PlayerPetInstance;
import com.planetrealms.skyblock.player.pet.ability.PetAbilities;
import com.planetrealms.skyblock.player.pet.ability.PetAbilityExecution;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;

@PRListener
public class PlayerCropTramplingListener implements Listener {
    private final PRPlayerManager playerManager = PRSkyblock.INSTANCE.getPlayerManager();

    @EventHandler(ignoreCancelled = true, priority = EventPriority.HIGH)
    private void onDamage(PlayerInteractEvent event) {
        final Player player = event.getPlayer();
        if (!event.hasBlock() || event.getClickedBlock().getType() != Material.FARMLAND || event.getAction() != Action.PHYSICAL)
            return;

        final PRPlayer prPlayer = this.playerManager.getFromCache(player.getUniqueId());
        final PlayerPetInstance petInstance = prPlayer.getSpawnedPet();

        if (petInstance != null) {
            final var context = new CropTramplingAbilityExecutionContext(event);
            final var execution = new PetAbilityExecution(context, petInstance);

            // ability was executed and event cancelled
            if (!PetAbilities.REGISTRY.CROP_TRAMPLING.handle(execution).isEmpty()) return;
        }
    }
}
