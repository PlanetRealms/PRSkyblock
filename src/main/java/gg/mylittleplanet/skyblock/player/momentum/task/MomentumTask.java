package gg.mylittleplanet.skyblock.player.momentum.task;

import gg.mylittleplanet.skyblock.player.momentum.MomentumData;
import gg.mylittleplanet.skyblock.player.pet.PlayerPetInstance;
import gg.mylittleplanet.skyblock.player.pet.skin.ability.PetSkinAbilities;
import gg.mylittleplanet.skyblock.player.pet.skin.ability.impl.momentum.MomentumTimeAbilityContext;
import gg.mylittleplanet.toolkit.date.CustomTimeUnit;
import gg.mylittleplanet.toolkit.task.AbstractTask;
import gg.mylittleplanet.toolkit.task.TaskConfiguration;
import gg.mylittleplanet.toolkit.task.TaskContext;
import org.jetbrains.annotations.NotNull;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

public class MomentumTask extends AbstractTask {

    private long lastTick = System.currentTimeMillis();

    public MomentumTask() {
        super(INSTANCE);
    }

    @Override
    protected @NotNull TaskConfiguration createConfiguration() {
        return TaskConfiguration.builder()
                .interval(1L)
                .timeUnit(CustomTimeUnit.SECONDS)
                .build();
    }

    @Override
    public void execute(@NotNull TaskContext taskContext) {
        INSTANCE.getPlayerManager().getValues().forEach(mlpPlayer -> {
            final MomentumData data = mlpPlayer.getMomentumData();
            if (data.isExpired()) {
                data.resetMomentumData();
                return;
            }

            long time = System.currentTimeMillis() - this.lastTick;
            final PlayerPetInstance petInstance = mlpPlayer.getSpawnedPet();
            if (petInstance != null) {
                final var context = new MomentumTimeAbilityContext(petInstance, data.getStreakTime());
                PetSkinAbilities.MOMENTUM_TIME.handle(context);

                time = context.getMomentumTime();
            }

            this.lastTick = System.currentTimeMillis();

            data.setStreakTime(data.getStreakTime() + time);
        });
    }
}
