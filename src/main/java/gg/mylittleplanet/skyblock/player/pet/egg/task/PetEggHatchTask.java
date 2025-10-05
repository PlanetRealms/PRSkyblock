package gg.mylittleplanet.skyblock.player.pet.egg.task;

import com.ticxo.modelengine.api.animation.handler.AnimationHandler;
import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.skyblock.planet.PlanetInstance;
import gg.mylittleplanet.skyblock.planet.PlanetManager;
import gg.mylittleplanet.toolkit.date.CustomTimeUnit;
import gg.mylittleplanet.toolkit.task.AbstractTask;
import gg.mylittleplanet.toolkit.task.TaskConfiguration;
import gg.mylittleplanet.toolkit.task.TaskContext;
import org.bukkit.plugin.java.JavaPlugin;
import org.jetbrains.annotations.NotNull;

import java.util.Collection;
import java.util.concurrent.ThreadLocalRandom;

// FIXME add cracking!
public class PetEggHatchTask extends AbstractTask {
    private final PlanetManager planetManager = MLPSkyblock.INSTANCE.getPlanetManager();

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

                    // chance to play shake animation
                    if (ThreadLocalRandom.current().nextDouble() < 0.05) {
                        final AnimationHandler animationHandler = petEggInstance.getActiveModel().getAnimationHandler();

                        if (animationHandler.isPlayingAnimation("shaking") || animationHandler.isPlayingAnimation("shaking2"))
                            return; // already playing an animation

                        final String animation = ThreadLocalRandom.current().nextBoolean()
                                ? "shaking"
                                : "shaking2";

                        animationHandler.playAnimation(animation, 0, 0, 1, false);
                        petEggInstance.getMob().getWorld().playSound(
                                petEggInstance.getMob().getLocation(),
                                "entity.parrot.fly",
                                3f,
                                0.01f
                        );
                    }
                });
    }
}
