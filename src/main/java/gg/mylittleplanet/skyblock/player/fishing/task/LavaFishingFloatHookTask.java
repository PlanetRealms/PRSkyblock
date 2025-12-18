package gg.mylittleplanet.skyblock.player.fishing.task;

import gg.mylittleplanet.toolkit.date.CustomTimeUnit;
import gg.mylittleplanet.toolkit.task.AbstractTask;
import gg.mylittleplanet.toolkit.task.TaskConfiguration;
import gg.mylittleplanet.toolkit.task.TaskContext;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.entity.FishHook;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.util.Vector;
import org.jetbrains.annotations.NotNull;

public class LavaFishingFloatHookTask extends AbstractTask {
    private final @NotNull FishHook fishHook;

    public LavaFishingFloatHookTask(@NotNull JavaPlugin plugin,
                                    @NotNull FishHook fishHook) {
        super(plugin);
        this.fishHook = fishHook;
    }

    @Override
    protected @NotNull TaskConfiguration createConfiguration() {
        return TaskConfiguration.builder()
                .continueCondition(fishHook::isValid)
                .interval(1L)
                .timeUnit(CustomTimeUnit.TICKS)
                .build();
    }

    @Override
    public void execute(@NotNull TaskContext taskContext) {
        this.fishHook.setFireTicks(0);

        final Location location = this.fishHook.getLocation();
        Block block = location.getBlock();
        if (block.getRelative(BlockFace.UP).getType() == Material.LAVA) {
            block = block.getRelative(BlockFace.UP);
        }

        double targetY = 1.0;
        double distance = location.getY() - block.getLocation().getBlockY();

        final Vector vector = this.fishHook.getVelocity();

        this.fishHook.setVelocity(new Vector(vector.getX(), targetY - distance, vector.getZ()));
    }
}

