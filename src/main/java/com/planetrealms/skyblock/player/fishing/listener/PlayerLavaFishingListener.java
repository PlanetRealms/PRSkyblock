package com.planetrealms.skyblock.player.fishing.listener;

import com.planetrealms.protocol.annotation.PRListener;
import com.planetrealms.skyblock.ability.impl.lava_fishing.LavaFishingAbilityExecutionContext;
import com.planetrealms.skyblock.player.PRPlayer;
import com.planetrealms.skyblock.player.fishing.FishingLiquidType;
import com.planetrealms.skyblock.player.fishing.event.PlayerStartFishingEvent;
import com.planetrealms.skyblock.player.fishing.task.FishingFloatHookTask;
import com.planetrealms.skyblock.player.pet.PlayerPetInstance;
import com.planetrealms.skyblock.player.pet.ability.PetAbilities;
import com.planetrealms.skyblock.player.pet.ability.PetAbilityExecution;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@PRListener
public class PlayerLavaFishingListener implements Listener {

    @EventHandler(ignoreCancelled = true, priority = EventPriority.NORMAL)
    private void onStartLavaFishing(PlayerStartFishingEvent event) {
        final var fishHookInstance = event.getFishHookInstance();
        final var hook = fishHookInstance.getFishHook();
        hook.setFireTicks(0);
        hook.setWaitTime(Integer.MAX_VALUE);

        if (event.getLiquidType() == FishingLiquidType.LAVA) {
            final PRPlayer PRPlayer = event.getPlayer();
            final PlayerPetInstance petInstance = PRPlayer.getSpawnedPet();
            if (petInstance != null) {
                final var context = new LavaFishingAbilityExecutionContext(event);
                final var execution = new PetAbilityExecution(context, petInstance);

                PetAbilities.REGISTRY.LAVA_FISHING.handle(execution);
            }else{
                event.setMinWaitTicks(-1);
                event.setMaxWaitTicks(-1);
            }
        }

        fishHookInstance.getTaskScheduler().schedule(
                new FishingFloatHookTask(
                        INSTANCE,
                        fishHookInstance,
                        event.getLiquidType(),
                        event.getMinWaitTicks(),
                        event.getMaxWaitTicks()
                )
        );
    }
}
