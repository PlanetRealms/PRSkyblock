package com.planetrealms.skyblock.player.listener;

import com.planetrealms.skyblock.PRSkyblock;
import com.planetrealms.protocol.annotation.PRListener;
import com.planetrealms.skyblock.player.PRPlayer;
import com.planetrealms.skyblock.player.PRPlayerManager;
import com.planetrealms.skyblock.player.pet.PlayerPetInstance;
import com.planetrealms.skyblock.player.pet.ability.PetAbilities;
import com.planetrealms.skyblock.player.pet.ability.PetAbilityExecution;
import com.planetrealms.skyblock.ability.impl.cancel_damage.CancelDamageAbilityExecutionContext;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageEvent;

@PRListener
public class PlayerDamageListener implements Listener {
    private final PRPlayerManager playerManager = PRSkyblock.INSTANCE.getPlayerManager();

    @EventHandler(ignoreCancelled = true, priority = EventPriority.HIGH)
    private void onDamage(EntityDamageEvent event) {
        if (!(event.getEntity() instanceof Player player)) return;

        final PRPlayer prPlayer = playerManager.getFromCache(player.getUniqueId());
        final PlayerPetInstance petInstance = prPlayer.getSpawnedPet();
        if (petInstance != null) {
            final var context = new CancelDamageAbilityExecutionContext(event);
            final var execution = new PetAbilityExecution(context, petInstance);

            // ability was executed and event cancelled
            if (!PetAbilities.REGISTRY.CANCEL_DAMAGE.handle(execution).isEmpty()) return;
        }
    }
}
