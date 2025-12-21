package gg.mylittleplanet.skyblock.player.fishing.task.caught;

import gg.mylittleplanet.skyblock.player.fishing.task.bite.FishingBiteTask.FishType;
import lombok.RequiredArgsConstructor;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.World;
import org.jetbrains.annotations.NotNull;

import java.util.Random;

@RequiredArgsConstructor
public class FishCatchParticles {
    private static final Random RANDOM = new Random();
    
    private final @NotNull FishType type;

    public void spawnBiteBurst(@NotNull World world, @NotNull Location loc) {
        if (this.type == FishType.LAVA) {
            world.spawnParticle(Particle.LAVA, loc, 8, 0.15, 0.05, 0.15, 0.03);
            world.playSound(loc, Sound.ENTITY_FISHING_BOBBER_RETRIEVE, 0.8f, 0.7f);
        } else {
            world.spawnParticle(Particle.SPLASH, loc, 12, 0.20, 0.10, 0.20, 0.02);
            world.spawnParticle(Particle.BUBBLE_COLUMN_UP, loc, 6, 0.15, 0.10, 0.15, 0.03);
            world.playSound(loc, Sound.ENTITY_FISHING_BOBBER_SPLASH, 1.0f, 0.8f);
        }
    }
    
    public void spawnStruggle(@NotNull World world, @NotNull Location loc) {
        world.spawnParticle(Particle.BUBBLE_POP, loc, 2, 0.10, 0.05, 0.10, 0.0);
        
        if (this.type == FishType.LAVA) {
            world.spawnParticle(Particle.DRIPPING_LAVA, loc, 3, 0.08, 0.03, 0.08, 0.02);
            if (RANDOM.nextFloat() < 0.3f) {
                world.playSound(loc, Sound.BLOCK_LAVA_POP, 0.4f, 0.6f + RANDOM.nextFloat() * 0.2f);
            }
        } else {
            world.spawnParticle(Particle.DRIPPING_WATER, loc, 3, 0.08, 0.03, 0.08, 0.02);
            if (RANDOM.nextFloat() < 0.3f) {
                world.playSound(loc, Sound.ENTITY_FISH_SWIM, 0.4f, 1.0f + RANDOM.nextFloat() * 0.2f);
            }
        }
    }
    
    public void spawnReset(@NotNull World world, @NotNull Location loc) {
        final Particle particle = this.type == FishType.LAVA ? Particle.SMOKE : Particle.BUBBLE;
        world.spawnParticle(particle, loc, 2, 0.12, 0.08, 0.12, this.type == FishType.LAVA ? 0.01 : 0.0);
    }
    
    public void spawnSuccess(@NotNull World world, @NotNull Location loc) {
        if (this.type == FishType.LAVA) {
            world.spawnParticle(Particle.LAVA, loc, 15, 0.25, 0.15, 0.25, 0.05);
            world.spawnParticle(Particle.FIREWORK, loc, 8, 0.20, 0.20, 0.20, 0.1);
            world.playSound(loc, Sound.ENTITY_PLAYER_LEVELUP, 0.6f, 1.2f);
        } else {
            world.spawnParticle(Particle.SPLASH, loc, 20, 0.30, 0.20, 0.30, 0.03);
            world.spawnParticle(Particle.FIREWORK, loc, 8, 0.20, 0.20, 0.20, 0.1);
            world.playSound(loc, Sound.ENTITY_PLAYER_LEVELUP, 0.8f, 1.4f);
            world.playSound(loc, Sound.ENTITY_FISHING_BOBBER_RETRIEVE, 1.0f, 1.0f);
        }
    }
}
