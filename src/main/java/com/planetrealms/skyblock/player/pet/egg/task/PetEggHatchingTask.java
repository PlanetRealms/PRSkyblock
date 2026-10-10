package com.planetrealms.skyblock.player.pet.egg.task;

import com.ticxo.modelengine.api.animation.handler.AnimationHandler;
import com.planetrealms.protocol.sound.PRSounds;
import com.planetrealms.skyblock.planet.PlanetInstance;
import com.planetrealms.skyblock.planet.PlanetManager;
import com.planetrealms.skyblock.player.pet.egg.PetEggInstance;
import com.planetrealms.toolkit.date.CustomTimeUnit;
import com.planetrealms.toolkit.task.AbstractTask;
import com.planetrealms.toolkit.task.TaskConfiguration;
import com.planetrealms.toolkit.task.TaskContext;
import org.bukkit.plugin.java.JavaPlugin;
import org.jetbrains.annotations.NotNull;

import java.util.concurrent.ThreadLocalRandom;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

public class PetEggHatchingTask extends AbstractTask {
    private final PlanetManager planetManager = INSTANCE.getPlanetManager();
    private final PRSounds sounds = INSTANCE.getSounds();

    public PetEggHatchingTask(@NotNull JavaPlugin plugin) {
        super(plugin);
    }

    @Override
    protected @NotNull TaskConfiguration createConfiguration() {
        return TaskConfiguration.builder()
                .async(false)
                .interval(1L)
                .timeUnit(CustomTimeUnit.SECONDS)
                .build();
    }

    @Override
    public void execute(@NotNull TaskContext taskContext) {
        final long now = System.currentTimeMillis();
        for (PlanetInstance planetInstance : planetManager.getValues()) {
            for (PetEggInstance petEggInstance : planetInstance.getSpawnedPetEggs()) {
                if (petEggInstance.getSpawnTimestamp() + 1000 >= now) continue;

                petEggInstance.update();

                if (petEggInstance.isHatched()) continue;
                if (ThreadLocalRandom.current().nextDouble() >= 0.05) continue;

                final AnimationHandler animationHandler = petEggInstance.getActiveModel().getAnimationHandler();
                if (animationHandler.isPlayingAnimation("shaking") || animationHandler.isPlayingAnimation("shaking2")) continue;

                final String animation = ThreadLocalRandom.current().nextBoolean()
                        ? "shaking"
                        : "shaking2";

                animationHandler.playAnimation(animation, 0, 0, 1, false);

                final var loc = petEggInstance.getLocation();
                sounds.get("pet-egg-shake").play(loc.getWorld(), loc.getX(), loc.getY(), loc.getZ());
            }
        }
    }
}
