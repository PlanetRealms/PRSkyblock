package gg.mylittleplanet.skyblock.player.pet.skin.listener;

import gg.mylittleplanet.skyblock.annotation.MLPListener;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import gg.mylittleplanet.skyblock.player.pet.PlayerPetInstance;
import gg.mylittleplanet.skyblock.player.pet.skin.ability.PetSkinAbilities;
import gg.mylittleplanet.skyblock.player.pet.skin.ability.impl.double_loot.DoubleOreAbilityContext;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@MLPListener
public class DoubleOreAbilityListener implements Listener {
    private final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();

    @EventHandler(priority = EventPriority.LOWEST, ignoreCancelled = true)
    public void onBreak(BlockBreakEvent event) {
        final Player player = event.getPlayer();
        if (event.getBlock().hasMetadata("blockbreakevent-ignore")) return;

        final MLPPlayer mlpPlayer = this.playerManager.getFromCache(player.getUniqueId());

        final PlayerPetInstance petInstance = mlpPlayer.getSpawnedPet();
        if (petInstance != null) {
            final var context = new DoubleOreAbilityContext(petInstance, event);
            PetSkinAbilities.DOUBLE_ORE.handle(context);

        }
    }
}
