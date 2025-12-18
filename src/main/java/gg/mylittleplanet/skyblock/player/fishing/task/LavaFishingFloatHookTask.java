package gg.mylittleplanet.skyblock.player.fishing.task;

import gg.mylittleplanet.toolkit.date.CustomTimeUnit;
import gg.mylittleplanet.toolkit.task.AbstractTask;
import gg.mylittleplanet.toolkit.task.TaskConfiguration;
import gg.mylittleplanet.toolkit.task.TaskContext;
import org.bukkit.Location;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.FishHook;
import org.bukkit.plugin.java.JavaPlugin;
import org.jetbrains.annotations.NotNull;

public class LavaFishingFloatHookTask extends AbstractTask {

    private final @NotNull FishHook fishHook;
    private final @NotNull ArmorStand carrier;

    // Bobbing animation parameters
    private static final double BOB_AMPLITUDE = 0.016;  // Height of the bob
    private static final double BOB_SPEED = 0.2;      // Speed of oscillation

    private double bobPhase = 0.0;
    private double baseY;

    public LavaFishingFloatHookTask(@NotNull JavaPlugin plugin,
                                    @NotNull FishHook fishHook,
                                    @NotNull ArmorStand carrier) {
        super(plugin);
        this.fishHook = fishHook;
        this.carrier = carrier;
        this.baseY = carrier.getLocation().getY();
    }

    @Override
    protected @NotNull TaskConfiguration createConfiguration() {
        return TaskConfiguration.builder()
                .continueCondition(this::isValid)
                .interval(1L)
                .initialDelay(10)
                .timeUnit(CustomTimeUnit.TICKS)
                .build();
    }

    private boolean isValid() {
        return fishHook.isValid() && carrier.isValid();
    }

    @Override
    public void execute(@NotNull TaskContext taskContext) {
        baseY = fishHook.getLocation().getY();

        fishHook.setInvisible(true);

        bobPhase += BOB_SPEED;
        final double bobOffset = -Math.sin(bobPhase) * BOB_AMPLITUDE;

        final Location newLocation = carrier.getLocation().clone();
        newLocation.setY(baseY + bobOffset);

        // Eject passengers before teleporting, then re-add otherwise the teleport doesn't work at all
       // fishHook.leaveVehicle();
        carrier.teleport(newLocation);
       // carrier.addPassenger(fishHook);
    }

    @Override
    public void onComplete(@NotNull TaskContext context, @NotNull CompletionReason reason) {
        if (carrier.isValid())
            carrier.remove();
    }
}