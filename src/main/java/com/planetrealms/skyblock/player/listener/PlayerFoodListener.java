package com.planetrealms.skyblock.player.listener;

import com.planetrealms.skyblock.PRSkyblock;
import com.planetrealms.skyblock.ability.impl.no_hunger.NoHungerAbilityExecutionContext;
import com.planetrealms.protocol.annotation.PRListener;
import com.planetrealms.skyblock.player.PRPlayer;
import com.planetrealms.skyblock.player.PRPlayerManager;
import com.planetrealms.skyblock.player.pet.PlayerPetInstance;
import com.planetrealms.skyblock.player.pet.ability.PetAbilities;
import com.planetrealms.skyblock.player.pet.ability.PetAbilityExecution;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.FoodLevelChangeEvent;

@PRListener
public class PlayerFoodListener implements Listener {
    private final PRPlayerManager playerManager = PRSkyblock.INSTANCE.getPlayerManager();

    @EventHandler(ignoreCancelled = true, priority = EventPriority.HIGH)
    private void onDamage(FoodLevelChangeEvent event) {
        final Player player = (Player) event.getEntity();
        if (player.getFoodLevel() <= event.getFoodLevel())
            return;

        final PRPlayer PRPlayer = this.playerManager.getFromCache(player.getUniqueId());
        if (PRPlayer == null) return;
        final PlayerPetInstance petInstance = PRPlayer.getSpawnedPet();

        if (petInstance != null) {
            final var context = new NoHungerAbilityExecutionContext(event);
            final var execution = new PetAbilityExecution(context, petInstance);

            // ability was executed and event cancelled
            if (!PetAbilities.REGISTRY.NO_HUNGER.handle(execution).isEmpty()) return;
        }
    }
}
