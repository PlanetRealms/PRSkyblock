package gg.mylittleplanet.skyblock.player.pet.egg.task;

import com.ticxo.modelengine.api.ModelEngineAPI;
import com.ticxo.modelengine.api.animation.handler.AnimationHandler;
import com.ticxo.modelengine.api.model.ActiveModel;
import com.ticxo.modelengine.api.model.ModeledEntity;
import gg.mylittleplanet.skyblock.config.MLPSounds;
import gg.mylittleplanet.skyblock.planet.PlanetInstance;
import gg.mylittleplanet.skyblock.planet.PlanetManager;
import gg.mylittleplanet.skyblock.player.pet.config.PetConfig;
import gg.mylittleplanet.skyblock.player.pet.egg.PetEggInstance;
import gg.mylittleplanet.toolkit.date.CustomTimeUnit;
import gg.mylittleplanet.toolkit.task.*;
import org.bukkit.entity.Mob;
import org.bukkit.plugin.java.JavaPlugin;
import org.jetbrains.annotations.NotNull;

import java.util.Collection;
import java.util.concurrent.ThreadLocalRandom;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

public class PetEggHatchTask extends AbstractTask {
    private final PlanetManager planetManager = INSTANCE.getPlanetManager();
    private final MLPSounds sounds = INSTANCE.getSounds();
    private final TaskScheduler taskScheduler = INSTANCE.getTaskScheduler();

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
                // wait at least 1 second before doing anything. This is done to prevent spawning two egg holos at once
                .filter(petEggInstance -> petEggInstance.getSpawnTimestamp() + 1000 < System.currentTimeMillis())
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
                        taskScheduler.schedule(Tasks.sync(INSTANCE, ctx ->
                                sounds.get("pet-egg-shake").play(mob.getLocation())
                        ));
                    }

                    // handle egg crack states
                    for (int i : PetConfig.Egg.CRACK_TIMES.get()) {
                        if (petEggInstance.getSpawnTimestamp() + i < System.currentTimeMillis()
                                && petEggInstance.getCrackStage() < PetConfig.Egg.CRACK_TIMES.get().indexOf(i)) {
                            this.changeModel(petEggInstance, PetConfig.Egg.CRACK_TIMES.get().indexOf(i));
                            break;
                        }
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
        taskScheduler.schedule(Tasks.sync(INSTANCE, ctx ->
                sounds.get("pet-egg-crack").play(mob.getLocation())
        ));

        instance.setCrackStage(crackedIndex);
    }
}
