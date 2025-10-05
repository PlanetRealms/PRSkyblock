package gg.mylittleplanet.skyblock.player.pet.egg.task;

import com.ticxo.modelengine.api.ModelEngineAPI;
import com.ticxo.modelengine.api.animation.handler.AnimationHandler;
import com.ticxo.modelengine.api.model.ActiveModel;
import com.ticxo.modelengine.api.model.ModeledEntity;
import gg.mylittleplanet.skyblock.planet.PlanetInstance;
import gg.mylittleplanet.skyblock.planet.PlanetManager;
import gg.mylittleplanet.skyblock.player.pet.config.PetConfig;
import gg.mylittleplanet.skyblock.player.pet.egg.PetEggInstance;
import gg.mylittleplanet.toolkit.date.CustomTimeUnit;
import gg.mylittleplanet.toolkit.task.AbstractTask;
import gg.mylittleplanet.toolkit.task.TaskConfiguration;
import gg.mylittleplanet.toolkit.task.TaskContext;
import gg.mylittleplanet.toolkit.task.Tasks;
import org.bukkit.entity.Mob;
import org.bukkit.plugin.java.JavaPlugin;
import org.jetbrains.annotations.NotNull;

import java.util.Collection;
import java.util.concurrent.ThreadLocalRandom;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

public class PetEggHatchTask extends AbstractTask {
    private final PlanetManager planetManager = INSTANCE.getPlanetManager();

    public PetEggHatchTask(@NotNull JavaPlugin plugin) {
        super(plugin);
    }

    @Override
    protected @NotNull TaskConfiguration createConfiguration() {
        return TaskConfiguration.builder()
                .async(true)
                .interval(1L)
                .timeUnit(CustomTimeUnit.SECONDS)
                .build();
    }

    @Override
    public void execute(@NotNull TaskContext taskContext) {
        planetManager.getValues().stream()
                .map(PlanetInstance::getSpawnedPetEggs)
                .flatMap(Collection::stream)
                .forEach(petEggInstance -> {
                    petEggInstance.update();

                    final Mob mob = petEggInstance.getMob();

                    // chance to play shake animation
                    if (ThreadLocalRandom.current().nextDouble() < 0.05) {
                        final AnimationHandler animationHandler = petEggInstance.getActiveModel().getAnimationHandler();

                        if (animationHandler.isPlayingAnimation("shaking") || animationHandler.isPlayingAnimation("shaking2"))
                            return; // already playing an animation

                        final String animation = ThreadLocalRandom.current().nextBoolean()
                                ? "shaking"
                                : "shaking2";

                        animationHandler.playAnimation(animation, 0, 0, 1, false);
                        // FIXME make configurable
                        mob.getWorld().playSound(
                                mob.getLocation(),
                                "entity.parrot.fly",
                                3f,
                                0.01f
                        );
                    }

                    // handle egg crack states
                    // FIXME make times configurable
                    if (petEggInstance.getSpawnTimestamp() + 25_000 < System.currentTimeMillis()) {
                        this.changeModel(petEggInstance, 2);
                    } else if (petEggInstance.getSpawnTimestamp() + 15_000 < System.currentTimeMillis()) {
                        this.changeModel(petEggInstance, 1);
                    } else if (petEggInstance.getSpawnTimestamp() + 5_000 < System.currentTimeMillis()) {
                        this.changeModel(petEggInstance, 0);
                    }
                });
    }

    private void changeModel(PetEggInstance instance, int crackedIndex) {
        final ModeledEntity modeledEntity = instance.getActiveModel().getModeledEntity();
        final Mob mob = instance.getMob();

        modeledEntity.getModels().keySet().forEach(modeledEntity::removeModel);

        final String modelId = PetConfig.Egg.MODELS.get().get(instance.getModelId()).get(crackedIndex);
        final ActiveModel activeModel = ModelEngineAPI.createActiveModel(modelId);
        modeledEntity.addModel(activeModel, true);
        INSTANCE.getTaskScheduler().schedule(Tasks.sync(INSTANCE, ctx ->
                // FIXME make configurable
                mob.getWorld().playSound(
                        mob.getLocation(),
                        "block.wool.hit",
                        3f,
                        0.5f
                )
        ));
    }
}
