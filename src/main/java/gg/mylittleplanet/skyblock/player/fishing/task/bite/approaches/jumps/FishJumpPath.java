package gg.mylittleplanet.skyblock.player.fishing.task.bite.approaches.jumps;

import org.bukkit.Location;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class FishJumpPath {
    private static final Random RANDOM = new Random();
    
    public static final int JUMP_DURATION_TICKS = 10;
    public static final int SUBMERGE_DURATION_TICKS = 6;
    public static final int TOTAL_PHASE_TICKS = JUMP_DURATION_TICKS + SUBMERGE_DURATION_TICKS;
    
    public static int computeJumpCount(@NotNull Location start, @NotNull Location hook) {
        final double horizontalDist = Math.hypot(hook.getX() - start.getX(), hook.getZ() - start.getZ());
        if (horizontalDist < 1.5) return 1;
        else if (horizontalDist < 3.0) return 2;
        else if (horizontalDist < 5.0) return 3;
        else return 4;
    }
    
    public static @NotNull List<@NotNull Location> prepareJumpTargets(@NotNull Location start,
                                                                      @NotNull Location hook,
                                                                      final int totalJumps) {
        final List<Location> targets = new ArrayList<>();
        
        for (int i = 0; i < totalJumps; i++) {
            final double t = i == totalJumps - 1 ? 1.0 : (double) (i + 1) / totalJumps;
            final double baseX = start.getX() + (hook.getX() - start.getX()) * t;
            final double baseZ = start.getZ() + (hook.getZ() - start.getZ()) * t;
            
            final double sideDir = (i % 2 == 0 ? 1.0 : -1.0);
            final double sideStrength = 0.4 + RANDOM.nextDouble() * 0.6;
            final double pathDx = hook.getX() - start.getX();
            final double pathDz = hook.getZ() - start.getZ();
            final double len = Math.hypot(pathDx, pathDz);
            
            final double offX = len > 0.0001 ? -pathDz / len * sideDir * sideStrength : 0;
            final double offZ = len > 0.0001 ? pathDx / len * sideDir * sideStrength : 0;
            
            final Location target = new Location(start.getWorld(), baseX + offX, start.getY(), baseZ + offZ);
            targets.add(i == totalJumps - 1 ? hook.clone() : target);
        }
        return targets;
    }
    
    public static @NotNull Location interpolateArc(@NotNull Location start, @NotNull Location target, final float progress) {
        final double dx = target.getX() - start.getX();
        final double dy = target.getY() - start.getY();
        final double dz = target.getZ() - start.getZ();
        final double distanceXZ = Math.hypot(dx, dz);
        final double arcHeight = Math.min(1.0, 0.35 * distanceXZ);
        
        final double x = start.getX() + dx * progress;
        final double z = start.getZ() + dz * progress;
        final double yCurve = arcHeight * 4 * progress * (1 - progress);
        final double y = start.getY() + dy * progress + yCurve;
        
        final double wiggle = Math.sin(progress * Math.PI * 2) * 0.15;
        if (distanceXZ > 0.0001) {
            final double nx = -dz / distanceXZ;
            final double nz = dx / distanceXZ;
            return new Location(start.getWorld(), x + nx * wiggle, y, z + nz * wiggle);
        }
        return new Location(start.getWorld(), x, y, z);
    }
}
