package gg.mylittleplanet.skyblock.player.fishing.task.bite.impl.jumps;

import gg.mylittleplanet.skyblock.player.fishing.FishingLiquidType;
import lombok.RequiredArgsConstructor;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.World;
import org.jetbrains.annotations.NotNull;

import java.util.Random;

@RequiredArgsConstructor
public class FishJumpParticles {
    private static final Random RANDOM = new Random();
    
    private @NotNull FishingLiquidType type;
    
    public void spawnStartBurst(@NotNull World world, @NotNull Location loc) {
        world.spawnParticle(this.getStartParticle(), loc, 12, 0.3, 0.3, 0.3, 0.02);
        if (this.type != FishingLiquidType.LAVA) {
            world.spawnParticle(Particle.DRIPPING_WATER, loc, 8, 0.25, 0.25, 0.25, 0.01);
        }
    }
    
    public void spawnSplash(@NotNull World world, @NotNull Location pos) {
        final Location splashLoc = pos.clone().add(0, 0.1, 0);
        
        if (this.type == FishingLiquidType.LAVA) {
            world.spawnParticle(Particle.LAVA, splashLoc, 6, 0.25, 0.10, 0.25, 0.01);
            world.spawnParticle(Particle.DRIPPING_LAVA, splashLoc, 10, 0.20, 0.20, 0.20, 0.05);
            world.playSound(splashLoc, Sound.ENTITY_GHAST_WARN, 0.7f, 0.9f + RANDOM.nextFloat() * 0.2f);
        } else {
            world.spawnParticle(Particle.SPLASH, splashLoc, 12, 0.30, 0.15, 0.30, 0.02);
            world.spawnParticle(Particle.BUBBLE_COLUMN_UP, splashLoc, 8, 0.25, 0.20, 0.25, 0.03);
            world.spawnParticle(Particle.DRIPPING_WATER, splashLoc, 6, 0.20, 0.20, 0.20, 0.01);
            world.playSound(splashLoc, Sound.ENTITY_FISHING_BOBBER_SPLASH, 1.0f, 0.8f + RANDOM.nextFloat() * 0.3f);
        }
    }
    
    public void spawnPhaseEffect(@NotNull World world, @NotNull Location pos, final boolean isJump) {
        if (isJump) {
            this.spawnTrail(world, pos);
        } else {
            this.spawnSubmerged(world, pos);
        }
    }
    
    private void spawnTrail(@NotNull World world, @NotNull Location pos) {
        world.spawnParticle(this.getTrailParticle(), pos, 3, 0.08, 0.08, 0.08, 0.02);
        if (this.type != FishingLiquidType.LAVA) {
            world.spawnParticle(Particle.SPLASH, pos, 1, 0.07, 0.07, 0.07, 0.01);
        }
        if (RANDOM.nextFloat() < 0.4f) {
            world.spawnParticle(Particle.BUBBLE_POP, pos, 1, 0.07, 0.07, 0.07, 0.0);
        }
    }
    
    private void spawnSubmerged(@NotNull World world, @NotNull Location pos) {
        if (this.type == FishingLiquidType.LAVA) {
            world.spawnParticle(Particle.DRIPPING_LAVA, pos, 6, 0.20, 0.15, 0.20, 0.04);
            world.spawnParticle(Particle.BUBBLE_POP, pos, 3, 0.10, 0.10, 0.10, 0.0);
        } else {
            world.spawnParticle(Particle.BUBBLE_COLUMN_UP, pos, 4, 0.20, 0.15, 0.20, 0.03);
            world.spawnParticle(Particle.DRIPPING_WATER, pos, 3, 0.15, 0.15, 0.15, 0.02);
        }
    }
    
    private @NotNull Particle getStartParticle() {
        return this.type == FishingLiquidType.LAVA ? Particle.DRIPPING_LAVA : Particle.BUBBLE_COLUMN_UP;
    }
    
    private @NotNull Particle getTrailParticle() {
        return this.type == FishingLiquidType.LAVA ? Particle.DRIPPING_LAVA : Particle.DRIPPING_WATER;
    }
}
