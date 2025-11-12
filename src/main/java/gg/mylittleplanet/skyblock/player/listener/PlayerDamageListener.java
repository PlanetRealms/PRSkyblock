package gg.mylittleplanet.skyblock.player.listener;

import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.skyblock.annotation.MLPListener;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import gg.mylittleplanet.skyblock.player.pet.PlayerPetInstance;
import gg.mylittleplanet.skyblock.player.pet.ability.PetAbilityExecution;
import gg.mylittleplanet.skyblock.ability.impl.cancel_damage.CancelDamageAbilityExecutionContext;
import gg.mylittleplanet.skyblock.player.pet.skin.ability.PetSkinAbilities;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageEvent;

@MLPListener
public class PlayerDamageListener implements Listener {
    private final MLPPlayerManager playerManager = MLPSkyblock.INSTANCE.getPlayerManager();

    @EventHandler(ignoreCancelled = true, priority = EventPriority.HIGH)
    private void onDamage(EntityDamageEvent event) {
        if (!(event.getEntity() instanceof Player player)) return;

        final MLPPlayer mlpPlayer = playerManager.getFromCache(player.getUniqueId());
        final PlayerPetInstance petInstance = mlpPlayer.getSpawnedPet();
        if (petInstance != null) {
            final var context = new CancelDamageAbilityExecutionContext(event);
            final var execution = new PetAbilityExecution(context, petInstance);

            // ability was executed and event cancelled
            if (!PetSkinAbilities.REGISTRY.CANCEL_DAMAGE.handle(execution).isEmpty()) return;
        }
    }
}
