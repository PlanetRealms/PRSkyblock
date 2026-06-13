package gg.mylittleplanet.skyblock.player.fishing.listener;

import gg.mylittleplanet.protocol.annotation.MLPListener;
import gg.mylittleplanet.skyblock.ability.impl.lava_fishing.LavaFishingAbilityExecutionContext;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.fishing.FishingLiquidType;
import gg.mylittleplanet.skyblock.player.fishing.event.PlayerStartFishingEvent;
import gg.mylittleplanet.skyblock.player.fishing.task.FishingFloatHookTask;
import gg.mylittleplanet.skyblock.player.pet.PlayerPetInstance;
import gg.mylittleplanet.skyblock.player.pet.ability.PetAbilities;
import gg.mylittleplanet.skyblock.player.pet.ability.PetAbilityExecution;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@MLPListener
public class PlayerLavaFishingListener implements Listener {

    @EventHandler(ignoreCancelled = true, priority = EventPriority.NORMAL)
    private void onStartLavaFishing(PlayerStartFishingEvent event) {
        final var fishHookInstance = event.getFishHookInstance();
        final var hook = fishHookInstance.getFishHook();
        hook.setFireTicks(0);
        hook.setWaitTime(Integer.MAX_VALUE);

        if (event.getLiquidType() == FishingLiquidType.LAVA) {
            final MLPPlayer mlpPlayer = event.getPlayer();
            final PlayerPetInstance petInstance = mlpPlayer.getSpawnedPet();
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
