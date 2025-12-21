package gg.mylittleplanet.skyblock.player.fishing.task.caught;

import gg.mylittleplanet.skyblock.player.fishing.task.bite.FishingBiteTask.FishType;
import gg.mylittleplanet.toolkit.date.CustomTimeUnit;
import gg.mylittleplanet.toolkit.task.AbstractTask;
import gg.mylittleplanet.toolkit.task.TaskConfiguration;
import gg.mylittleplanet.toolkit.task.TaskContext;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.FishHook;
import org.bukkit.plugin.java.JavaPlugin;
import org.jetbrains.annotations.NotNull;

import java.util.Random;

public class FishCatchTask extends AbstractTask {
    private static final Random RANDOM = new Random();
    
    private final @NotNull FishHook fishHook;
    private final @NotNull ArmorStand carrier;
    private final double baseY;
    private final @NotNull FishType fishType;
    private final @NotNull FishCatchParticles particles;
    private final @NotNull FishCatchState state;
    private int stateTicks = 0;

    public FishCatchTask(@NotNull JavaPlugin plugin,
                         @NotNull FishHook fishHook,
                         @NotNull ArmorStand carrier,
                         double baseY,
                         @NotNull FishType fishType) {
        super(plugin);
        this.fishHook = fishHook;
        this.carrier = carrier;
        this.baseY = baseY;
        this.fishType = fishType;
        this.particles = new FishCatchParticles(fishType);
        this.state = new FishCatchState(this.baseY);
    }

    @Override
    protected @NotNull TaskConfiguration createConfiguration() {
        return TaskConfiguration.builder()
                .continueCondition(this::isValid)
                .interval(1L)
                .timeUnit(CustomTimeUnit.TICKS)
                .build();
    }

    private boolean isValid() {
        return this.fishHook.isValid() && this.carrier.isValid();
    }

    @Override
    public void onStart(@NotNull TaskContext context) {
        final World world = this.carrier.getWorld();
        this.particles.spawnBiteBurst(world, this.carrier.getLocation());
        
        this.state.reset();
        this.stateTicks = 0;
    }

    @Override
    public void execute(@NotNull TaskContext taskContext) {
        if (!this.isValid()) {
            taskContext.cancel();
            return;
        }
        
        // Keep fire-free for lava fish
        if (this.fishType == FishType.LAVA) {
            this.fishHook.setFireTicks(0);
            this.carrier.setFireTicks(0);
        }
        
        final World world = this.carrier.getWorld();

        final Location loc = this.carrier.getLocation();
        this.state.update(this.stateTicks++, loc, world, taskContext, this.fishHook, this.carrier);
    }
}
