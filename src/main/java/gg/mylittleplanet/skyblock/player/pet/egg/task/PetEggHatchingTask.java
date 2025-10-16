package gg.mylittleplanet.skyblock.player.pet.egg.task;

import com.ticxo.modelengine.api.animation.handler.AnimationHandler;
import gg.mylittleplanet.skyblock.config.MLPSounds;
import gg.mylittleplanet.skyblock.planet.PlanetInstance;
import gg.mylittleplanet.skyblock.planet.PlanetManager;
import gg.mylittleplanet.toolkit.date.CustomTimeUnit;
import gg.mylittleplanet.toolkit.task.*;
import org.bukkit.plugin.java.JavaPlugin;
import org.jetbrains.annotations.NotNull;

import java.util.Collection;
import java.util.concurrent.ThreadLocalRandom;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

public class PetEggHatchingTask extends AbstractTask {
    private final PlanetManager planetManager = INSTANCE.getPlanetManager();
    private final MLPSounds sounds = INSTANCE.getSounds();
    private final TaskScheduler taskScheduler = INSTANCE.getTaskScheduler();

    public PetEggHatchingTask(@NotNull JavaPlugin plugin) {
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

                    // chance to play shake animation
                    if (!petEggInstance.isHatched() && ThreadLocalRandom.current().nextDouble() < 0.05) {
                        final AnimationHandler animationHandler = petEggInstance.getActiveModel().getAnimationHandler();

                        if (animationHandler.isPlayingAnimation("shaking") || animationHandler.isPlayingAnimation("shaking2"))
                            return; // already playing an animation

                        final String animation = ThreadLocalRandom.current().nextBoolean()
                                ? "shaking"
                                : "shaking2";

                        animationHandler.playAnimation(animation, 0, 0, 1, false);
                        taskScheduler.schedule(Tasks.sync(INSTANCE, ctx ->
                                sounds.get("pet-egg-shake").play(petEggInstance.getLocation())
                        ));
                    }
                });
    }
}
