package com.planetrealms.skyblock.player.pet.egg.task;

import com.ticxo.modelengine.api.ModelEngineAPI;
import com.ticxo.modelengine.api.animation.handler.AnimationHandler;
import com.ticxo.modelengine.api.model.ActiveModel;
import com.ticxo.modelengine.api.model.ModeledEntity;
import com.planetrealms.protocol.sound.PRSounds;
import com.planetrealms.skyblock.player.pet.egg.PetEggInstance;
import com.planetrealms.toolkit.task.AbstractTask;
import com.planetrealms.toolkit.task.TaskConfiguration;
import com.planetrealms.toolkit.task.TaskContext;
import com.planetrealms.toolkit.task.Tasks;
import org.bukkit.plugin.java.JavaPlugin;
import org.jetbrains.annotations.NotNull;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

public class PetEggHatchedPickupTask extends AbstractTask {
    private final PRSounds sounds = INSTANCE.getSounds();

    private final @NotNull PetEggInstance petEggInstance;
    private final @NotNull Runnable callback;
    private String lastAnimation;

    public PetEggHatchedPickupTask(@NotNull JavaPlugin plugin,
                                   @NotNull PetEggInstance petEggInstance,
                                   @NotNull Runnable callback) {
        super(plugin);
        this.petEggInstance = petEggInstance;
        this.callback = callback;
    }

    @Override
    protected @NotNull TaskConfiguration createConfiguration() {
        return TaskConfiguration.builder()
                .interval(30L)
                .repetitions(this.petEggInstance.getTier().crackedModels().size() + 1L)
                .continueCondition(ctx -> this.petEggInstance.getPlanetInstance()
                        .getSpawnedPetEggs()
                        .contains(this.petEggInstance))
                .build();
    }

    @Override
    public void execute(@NotNull TaskContext taskContext) {
        // The last execution is a delay before granting the pet.
        if (taskContext.getExecutionCount() == this.getConfiguration().getRepetitions() - 1)
            return;

        final int nextStage = this.petEggInstance.getCrackStage() + 1;
        this.changeModel(this.petEggInstance, nextStage);

        final AnimationHandler animationHandler = this.petEggInstance.getActiveModel().getAnimationHandler();
        final String animation = "shaking".equals(this.lastAnimation) ? "shaking2" : "shaking";
        animationHandler.playAnimation(animation, 0, 0, 1, true);
        this.lastAnimation = animation;

        final var location = this.petEggInstance.getLocation();
        sounds.get("pet-egg-shake").play(location.getWorld(), location.getX(), location.getY(), location.getZ());
    }

    private void changeModel(@NotNull PetEggInstance instance, int crackedIndex) {
        final var models = instance.getTier().crackedModels();
        final String previousModelId = instance.getCrackStage() < 0
                ? instance.getModelId()
                : models.get(instance.getCrackStage());
        final String modelId = models.get(crackedIndex);
        final ActiveModel newModel = ModelEngineAPI.createActiveModel(modelId);
        final ModeledEntity modeledEntity = ModelEngineAPI.getModeledEntity(instance.getMob());

        modeledEntity.addModel(newModel, true);
        // Hide the old model inside the new one briefly to avoid flickering.
        INSTANCE.getTaskScheduler().schedule(Tasks.later(INSTANCE, 3, ctx ->
                modeledEntity.removeModel(previousModelId).ifPresent(ActiveModel::destroy)
        ));
        instance.setActiveModel(newModel);
        instance.setCrackStage(crackedIndex);

        final var location = instance.getLocation();
        sounds.get("pet-egg-crack").play(location.getWorld(), location.getX(), location.getY(), location.getZ());
    }

    @Override
    public void onComplete(@NotNull TaskContext context, @NotNull CompletionReason reason) {
        if (reason == CompletionReason.REPETITIONS_REACHED)
            this.callback.run();
        else
            this.petEggInstance.setOpening(false);
    }
}
