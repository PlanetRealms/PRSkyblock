package gg.mylittleplanet.skyblock.player.listener;

import gg.mylittleplanet.skyblock.ability.impl.sell_boost.SellBoostAbilityExecutionContext;
import gg.mylittleplanet.protocol.annotation.MLPListener;
import gg.mylittleplanet.skyblock.booster.BoosterManager;
import gg.mylittleplanet.skyblock.booster.BoosterType;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.event.sell.PlayerSellEvent;
import gg.mylittleplanet.skyblock.player.pet.PlayerPetInstance;
import gg.mylittleplanet.skyblock.player.pet.ability.PetAbilities;
import gg.mylittleplanet.skyblock.player.pet.ability.PetAbilityExecution;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.inventory.ItemStack;

import java.util.Map;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@MLPListener
public class PlayerSellListener implements Listener {
    private final BoosterManager boosterManager = INSTANCE.getBoosterManager();

    @EventHandler
    public void onSell(PlayerSellEvent event) {
        final MLPPlayer mlpPlayer = event.getPlayer();
        final PlayerPetInstance petInstance = mlpPlayer.getSpawnedPet();
        if (petInstance != null) {
            final var context = new SellBoostAbilityExecutionContext(event);
            final var execution = new PetAbilityExecution(context, petInstance);

            PetAbilities.REGISTRY.SELL_BOOST.handle(execution);
        }

        final float multiplier = this.boosterManager.getPlanetBooster(mlpPlayer.getPlayerId(), BoosterType.SELL);
        if (multiplier > 0.0f) {
            final Map<ItemStack, Integer> worthMap = event.getWorthMap();
            for (Map.Entry<ItemStack, Integer> entry : worthMap.entrySet())
                entry.setValue((int) (entry.getValue() * multiplier));
        }
    }
}
