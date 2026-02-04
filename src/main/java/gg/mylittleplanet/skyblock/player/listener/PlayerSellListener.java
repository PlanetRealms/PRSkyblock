package gg.mylittleplanet.skyblock.player.listener;

import gg.mylittleplanet.skyblock.ability.impl.sell_boost.SellBoostAbilityExecutionContext;
import gg.mylittleplanet.protocol.annotation.MLPListener;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.event.sell.PlayerSellEvent;
import gg.mylittleplanet.skyblock.player.pet.PlayerPetInstance;
import gg.mylittleplanet.skyblock.player.pet.ability.PetAbilities;
import gg.mylittleplanet.skyblock.player.pet.ability.PetAbilityExecution;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;

@MLPListener
public class PlayerSellListener implements Listener {

    @EventHandler
    public void onSell(PlayerSellEvent event) {
        final MLPPlayer mlpPlayer = event.getPlayer();
        final PlayerPetInstance petInstance = mlpPlayer.getSpawnedPet();
        if (petInstance != null) {
            final var context = new SellBoostAbilityExecutionContext(event);
            final var execution = new PetAbilityExecution(context, petInstance);

            PetAbilities.REGISTRY.SELL_BOOST.handle(execution);
        }
    }
}
