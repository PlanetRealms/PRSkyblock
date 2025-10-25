package gg.mylittleplanet.skyblock.player.listener;

import gg.mylittleplanet.skyblock.annotation.MLPListener;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import gg.mylittleplanet.skyblock.player.pet.PlayerPetInstance;
import gg.mylittleplanet.skyblock.player.pet.skin.ability.PetSkinAbilities;
import gg.mylittleplanet.skyblock.player.pet.skin.ability.impl.drop_to_inv.DropToInvAbility;
import gg.mylittleplanet.skyblock.player.pet.skin.ability.impl.drop_to_inv.DropToInvAbilityContext;
import gg.mylittleplanet.skyblock.player.pet.skin.ability.impl.smelt.SmeltAbility;
import gg.mylittleplanet.skyblock.player.pet.skin.ability.impl.smelt.SmeltAbilityContext;
import org.bukkit.damage.DamageType;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDeathEvent;

import java.util.ArrayList;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@MLPListener
public class PlayerKillMobListener implements Listener {
    private final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();

    @EventHandler(ignoreCancelled = true, priority = EventPriority.HIGH)
    private void onBlockBreak(EntityDeathEvent event) {
        if (event.getDamageSource().getDamageType().equals(DamageType.GENERIC_KILL)) return;

        final Entity entity = event.getEntity();
        final Player player = event.getEntity().getKiller();
        if (player == null) return;

        final MLPPlayer mlpPlayer = playerManager.getFromCache(player.getUniqueId());
        final PlayerPetInstance petInstance = mlpPlayer.getSpawnedPet();

        if (petInstance != null && !event.getDrops().isEmpty()) {
            final var smeltContext = new SmeltAbilityContext(
                    petInstance,
                    SmeltAbility.DropType.ENTITY_DROPS,
                    event.getDrops(),
                    new ArrayList<>()
            );

            // check if was executed
            if (!PetSkinAbilities.SMELT.handle(smeltContext).isEmpty()) {
                event.getDrops().clear();
                event.getDrops().addAll(smeltContext.getProcessedDrops());
            }

            final var dropsToInvContext = new DropToInvAbilityContext(
                    petInstance,
                    DropToInvAbility.Type.ENTITY_DROPS,
                    entity.getLocation(),
                    event.getDrops()
            );
            if (!PetSkinAbilities.DROP_TO_INV.handle(dropsToInvContext).isEmpty())
                event.getDrops().clear();
        }
    }
}
