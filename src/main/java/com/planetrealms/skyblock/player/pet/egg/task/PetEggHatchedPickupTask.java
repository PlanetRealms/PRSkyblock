package com.planetrealms.skyblock.player.pet.egg.task;

import com.ticxo.modelengine.api.ModelEngineAPI;
import com.ticxo.modelengine.api.animation.handler.AnimationHandler;
import com.ticxo.modelengine.api.model.ActiveModel;
import com.ticxo.modelengine.api.model.ModeledEntity;
import com.planetrealms.protocol.sound.PRSounds;
import com.planetrealms.skyblock.player.pet.config.PetConfig;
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
                .repetitions(4L)
                .build();
    }

    @Override
    public void execute(@NotNull TaskContext taskContext) {
        // last execution, do not shake anymore, this is only to provide delay
        if (taskContext.getExecutionCount() == this.getConfiguration().getRepetitions() - 1)
            return;

        // handle egg crack states
        final int crackStage = petEggInstance.getCrackStage();
        this.changeModel(petEggInstance, crackStage + 1);

        final AnimationHandler animationHandler = petEggInstance.getActiveModel().getAnimationHandler();

        // alternate between two shaking animations
        final String anim = lastAnimation == null
                ? "shaking"
                : lastAnimation.equals("shaking")
                ? "shaking2"
                : "shaking";
        animationHandler.playAnimation(anim, 0, 0, 1, true);
        this.lastAnimation = anim;

        final var loc = petEggInstance.getLocation();
        sounds.get("pet-egg-shake").play(loc.getWorld(), loc.getX(), loc.getY(), loc.getZ());
    }

    private void changeModel(PetEggInstance instance, int newCrackedIndex) {
        var list = PetConfig.Egg.MODELS.get().get(instance.getModelId());
        final String previousEggModelId = instance.getCrackStage() < 0
                ? instance.getModelId()
                : list.get(instance.getCrackStage());
        final String eggModelId = list.get(newCrackedIndex);
        final ActiveModel activeModel = ModelEngineAPI.createActiveModel(eggModelId);
        final ModeledEntity modeledEntity = ModelEngineAPI.getModeledEntity(instance.getMob());

        modeledEntity.addModel(activeModel, true);
        // prevent flicker from changing the model. This will kind of hide it inside the new model before destroying the previous one
        INSTANCE.getTaskScheduler().schedule(Tasks.later(INSTANCE, 3, ctx ->
                modeledEntity.removeModel(previousEggModelId).ifPresent(ActiveModel::destroy)
        ));
        instance.setActiveModel(activeModel);

        final var loc = instance.getLocation();
        sounds.get("pet-egg-crack").play(loc.getWorld(), loc.getX(), loc.getY(), loc.getZ());

        instance.setCrackStage(newCrackedIndex);
    }

    @Override
    public void onComplete(@NotNull TaskContext context, @NotNull CompletionReason reason) {
        callback.run();
    }
}
