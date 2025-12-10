package gg.mylittleplanet.skyblock.player.fishing.task;

import gg.mylittleplanet.toolkit.date.CustomTimeUnit;
import gg.mylittleplanet.toolkit.task.AbstractTask;
import gg.mylittleplanet.toolkit.task.TaskConfiguration;
import gg.mylittleplanet.toolkit.task.TaskContext;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.entity.FishHook;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.util.Vector;
import org.jetbrains.annotations.NotNull;

public class LavaFishingFloatHookTask extends AbstractTask {

    private final @NotNull FishHook fishHook;

    private static final double BOB_AMPLITUDE = 0.06;
    private static final double BOB_FREQUENCY = 0.08;

    private double bobPhase;
    private Double surfaceY = null;
    private int ticksInLava = 0;

    public LavaFishingFloatHookTask(@NotNull JavaPlugin plugin, @NotNull FishHook fishHook) {
        super(plugin);
        this.fishHook = fishHook;
        this.bobPhase = Math.random() * Math.PI * 2;
    }

    @Override
    protected @NotNull TaskConfiguration createConfiguration() {
        return TaskConfiguration.builder()
                .continueCondition(() -> fishHook.isValid() && !fishHook.isDead())
                .interval(1L)
                .timeUnit(CustomTimeUnit.TICKS)
                .build();
    }

    @Override
    public void execute(@NotNull TaskContext taskContext) {
        // Check if hook is in or near lava
        Location loc = fishHook.getLocation();
        Block block = loc.getBlock();
        Block blockBelow = loc.getBlock().getRelative(0, -1, 0);

        boolean inOrOnLava = block.getType() == Material.LAVA ||
                blockBelow.getType() == Material.LAVA ||
                fishHook.isInLava();

        if (!inOrOnLava) {
            surfaceY = null;
            ticksInLava = 0;
            fishHook.setGravity(true);
            return;
        }

        ticksInLava++;
        fishHook.setGravity(false);

        // Find surface once
        if (surfaceY == null) {
            surfaceY = findLavaSurfaceY(loc);
            System.out.println("Found lava surface at Y: " + surfaceY);
        }

        double targetY = surfaceY - 0.2;

        // First 20 ticks: rise to surface
        if (ticksInLava < 20) {
            double currentY = loc.getY();
            if (currentY < targetY) {
                double newY = Math.min(currentY + 0.1, targetY);
                loc.setY(newY);
                fishHook.teleport(loc);
            }
            fishHook.setVelocity(new Vector(0, 0, 0));
            System.out.println("Rising: " + loc.getY() + " -> " + targetY);
            return;
        }

        // After reaching surface: bob
        bobPhase += BOB_FREQUENCY;
        double bobOffset = Math.sin(bobPhase) * BOB_AMPLITUDE;

        double newY = targetY + bobOffset;
        loc.setY(newY);
        fishHook.teleport(loc);
        fishHook.setVelocity(new Vector(0, 0, 0));

        System.out.println("Bobbing at Y: " + newY + " | Phase: " + bobPhase + " | Offset: " + bobOffset);
    }

    private double findLavaSurfaceY(Location loc) {
        int x = loc.getBlockX();
        int z = loc.getBlockZ();
        int y = loc.getBlockY();

        // Search from current position upward
        for (int checkY = y; checkY < loc.getWorld().getMaxHeight(); checkY++) {
            Block current = loc.getWorld().getBlockAt(x, checkY, z);
            Block above = loc.getWorld().getBlockAt(x, checkY + 1, z);

            if (current.getType() == Material.LAVA && above.getType() != Material.LAVA) {
                return checkY + 0.9; // Top of lava block
            }
        }

        return y + 0.9;
    }
}