package com.planetrealms.skyblock.player.listener;

import com.planetrealms.skyblock.ability.impl.sell_boost.SellBoostAbilityExecutionContext;
import com.planetrealms.protocol.annotation.PRListener;
import com.planetrealms.skyblock.booster.BoosterManager;
import com.planetrealms.protocol.booster.BoosterType;
import com.planetrealms.skyblock.player.PRPlayer;
import com.planetrealms.skyblock.player.event.sell.PlayerSellEvent;
import com.planetrealms.skyblock.player.pet.PlayerPetInstance;
import com.planetrealms.skyblock.player.pet.ability.PetAbilities;
import com.planetrealms.skyblock.player.pet.ability.PetAbilityExecution;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.inventory.ItemStack;

import java.util.Map;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@PRListener
public class PlayerSellListener implements Listener {
    private final BoosterManager boosterManager = INSTANCE.getBoosterManager();

    @EventHandler
    public void onSell(PlayerSellEvent event) {
        final PRPlayer prPlayer = event.getPlayer();
        final PlayerPetInstance petInstance = prPlayer.getSpawnedPet();
        if (petInstance != null) {
            final var context = new SellBoostAbilityExecutionContext(event);
            final var execution = new PetAbilityExecution(context, petInstance);

            PetAbilities.REGISTRY.SELL_BOOST.handle(execution);
        }

        final float multiplier = this.boosterManager.getPlanetBooster(prPlayer.getPlayerId(), BoosterType.SELL);
        if (multiplier > 0.0f) {
            final Map<ItemStack, Integer> worthMap = event.getWorthMap();
            for (Map.Entry<ItemStack, Integer> entry : worthMap.entrySet())
                entry.setValue((int) (entry.getValue() * multiplier));
        }
    }
}
