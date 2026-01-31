package gg.mylittleplanet.skyblock.player.fishing.task.bite.approaches.line;

import gg.mylittleplanet.skyblock.player.fishing.FishingLiquidType;
import lombok.RequiredArgsConstructor;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.World;
import org.jetbrains.annotations.NotNull;

import java.util.Random;

@RequiredArgsConstructor
public class FishLineParticles {
    private static final Random RANDOM = new Random();
    
    private final @NotNull FishingLiquidType type;

    public void spawnStartBurst(@NotNull World world, @NotNull Location loc) {
        world.spawnParticle(this.getMainParticle(), loc, 12, 0.35, 0.35, 0.35, 0.02);
        world.spawnParticle(this.getBurstParticle(), loc, 4, 0.3, 0.15, 0.3, 0.01);
        world.playSound(loc, this.getStartSound(), 0.6f, 0.8f + RANDOM.nextFloat() * 0.3f);
    }
    
    public void spawnTrail(@NotNull World world, @NotNull Location pos, final float progress, final int tick) {
        final int count = 2 + (int) (8 * (0.3f + 0.7f * progress));
        world.spawnParticle(this.getMainParticle(), pos, count, 0.07, 0.07, 0.07, 0.02);
        
        if (RANDOM.nextFloat() < 0.25f) this.spawnTrailAccent(world, pos);
        if (RANDOM.nextFloat() < 0.1f + 0.2f * progress) this.spawnNearHookEffect(world, pos);
        if (RANDOM.nextFloat() < 0.2f + 0.4f * progress) world.spawnParticle(Particle.BUBBLE_POP, pos, 1, 0.05, 0.05, 0.05, 0.0);
        
        if (tick % 10 == 0) this.playAmbient(world, pos);
        if (progress > 0.9f && tick % 5 == 0) this.spawnEndBurst(world, pos);
    }
    
    private void spawnTrailAccent(@NotNull World world, @NotNull Location pos) {
        final Particle accent = this.type == FishingLiquidType.LAVA ? Particle.FLAME : Particle.SPLASH;
        final float offset = this.type == FishingLiquidType.LAVA ? 0.03f : 0.05f;
        world.spawnParticle(accent, pos, 1, offset, offset, offset, this.type == FishingLiquidType.LAVA ? 0.0f : 0.01f);
    }
    
    private void spawnNearHookEffect(@NotNull World world, @NotNull Location pos) {
        final Particle effect = this.type == FishingLiquidType.LAVA ? Particle.SMALL_FLAME : Particle.BUBBLE_COLUMN_UP;
        final float speed = this.type == FishingLiquidType.LAVA ? 0.01f : 0.03f;
        world.spawnParticle(effect, pos, 1, 0.08, 0.08, 0.08, speed);
    }
    
    private void spawnEndBurst(@NotNull World world, @NotNull Location pos) {
        final int count = this.type == FishingLiquidType.LAVA ? 3 : 4;
        final float ox = this.type == FishingLiquidType.LAVA ? 0.15f : 0.20f;
        final float oy = this.type == FishingLiquidType.LAVA ? 0.10f : 0.15f;
        final float oz = this.type == FishingLiquidType.LAVA ? 0.15f : 0.20f;
        world.spawnParticle(this.getBurstParticle(), pos, count, ox, oy, oz, 0.01f);
        final float vol = this.type == FishingLiquidType.LAVA ? 0.7f : 0.9f;
        final float pitch = this.type == FishingLiquidType.LAVA ? 1.0f : 0.8f;
        world.playSound(pos, this.getEndSound(), vol, pitch + RANDOM.nextFloat() * 0.3f);
    }
    
    private @NotNull Particle getMainParticle() {
        return this.type == FishingLiquidType.LAVA ? Particle.DRIPPING_LAVA : Particle.DRIPPING_WATER;
    }
    
    private @NotNull Particle getBurstParticle() {
        return this.type == FishingLiquidType.LAVA ? Particle.LAVA : Particle.SPLASH;
    }
    
    private @NotNull Sound getStartSound() {
        return this.type == FishingLiquidType.LAVA ? Sound.BLOCK_LAVA_POP : Sound.ENTITY_FISHING_BOBBER_SPLASH;
    }
    
    private @NotNull Sound getEndSound() {
        return this.getStartSound();
    }
    
    private void playAmbient(@NotNull World world, @NotNull Location pos) {
        final Sound sound = this.type == FishingLiquidType.LAVA ? Sound.BLOCK_FIRE_AMBIENT : Sound.AMBIENT_UNDERWATER_LOOP;
        world.playSound(pos, sound, 0.25f, 0.9f + RANDOM.nextFloat() * 0.2f);
    }
}
