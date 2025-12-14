package gg.mylittleplanet.skyblock.player.fishing.task;

import gg.mylittleplanet.toolkit.date.CustomTimeUnit;
import gg.mylittleplanet.toolkit.task.AbstractTask;
import gg.mylittleplanet.toolkit.task.TaskConfiguration;
import gg.mylittleplanet.toolkit.task.TaskContext;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.FishHook;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.util.Vector;
import org.jetbrains.annotations.NotNull;

public class LavaFishingFloatHookTask extends AbstractTask {

    private static final double BASE_BUOYANCY = 0.04;
    private static final double BUOYANCY_PER_BLOCK = 0.06;
    private static final double MAX_BUOYANCY = 0.35;

    private final @NotNull FishHook fishHook;

    public LavaFishingFloatHookTask(@NotNull JavaPlugin plugin, @NotNull FishHook fishHook) {
        super(plugin);
        this.fishHook = fishHook;
    }

    @Override
    protected @NotNull TaskConfiguration createConfiguration() {
        return TaskConfiguration.builder()
                .continueCondition(fishHook::isValid)
                .interval(4L)
                .timeUnit(CustomTimeUnit.TICKS)
                .build();
    }

    @Override
    public void execute(@NotNull TaskContext taskContext) {
        if (!this.isInLava(fishHook.getLocation()))
            return;

        final int depth = this.calculateLavaDepth(fishHook.getLocation());
        final double surfaceY = this.calculateLavaSurfaceY(fishHook.getLocation());
        final double hookY = fishHook.getLocation().getY();

        double buoyancy;

        if (depth == 1) {
            // Near surface - apply force based on how far below surface we are
            double distanceToSurface = surfaceY - hookY;
            buoyancy = Math.max(0.02, distanceToSurface * 0.3);
        } else {
            // Deep in lava - use depth-based buoyancy
            buoyancy = Math.min(BASE_BUOYANCY + (depth * BUOYANCY_PER_BLOCK), MAX_BUOYANCY);
        }

        final Vector velocity = fishHook.getVelocity();
        fishHook.setVelocity(new Vector(velocity.getX() * 0.9, buoyancy, velocity.getZ() * 0.9));
    }

    private double calculateLavaSurfaceY(@NotNull Location location) {
        final Location check = location.clone();

        while (check.getBlock().getType() == Material.LAVA) {
            check.add(0, 1, 0);
        }

        // Return Y position just below the surface (peeking out effect)
        return check.getBlockY() - 0.15;
    }

    private boolean isInLava(@NotNull Location location) {
        return location.getBlock().getType() == Material.LAVA;
    }

    private int calculateLavaDepth(@NotNull Location location) {
        int depth = 0;
        final Location check = location.clone();

        while (check.getBlock().getType() == Material.LAVA) {
            depth++;
            check.add(0, 1, 0);
        }

        return depth;
    }
}