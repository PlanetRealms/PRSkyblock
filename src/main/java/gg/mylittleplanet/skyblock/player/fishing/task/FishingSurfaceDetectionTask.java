package gg.mylittleplanet.skyblock.player.fishing.task;

import gg.mylittleplanet.skyblock.player.fishing.event.PlayerStartFishingEvent;
import gg.mylittleplanet.skyblock.player.fishing.event.PlayerThrowFishingHookEvent;
import gg.mylittleplanet.toolkit.task.AbstractTask;
import gg.mylittleplanet.toolkit.task.TaskConfiguration;
import gg.mylittleplanet.toolkit.task.TaskContext;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.FishHook;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.util.Vector;
import org.jetbrains.annotations.NotNull;

public class FishingSurfaceDetectionTask extends AbstractTask {
    private final @NotNull PlayerThrowFishingHookEvent event;
    private final FishHook fishHook;

    public FishingSurfaceDetectionTask(@NotNull JavaPlugin plugin, @NotNull PlayerThrowFishingHookEvent event) {
        super(plugin);
        this.event = event;
        this.fishHook = event.getHook();
    }

    @Override
    protected @NotNull TaskConfiguration createConfiguration() {
        return TaskConfiguration.builder()
                .continueCondition(fishHook::isValid)
                .interval(1L)
                .build();
    }

    @Override
    public void execute(@NotNull TaskContext taskContext) {
        final Location current = fishHook.getLocation();
        final var velocity = fishHook.getVelocity();
        // next-tick prediction
        final Location predicted = current.clone().add(velocity.clone().subtract(new Vector(0, 0.2, 0)));

        if (predicted.getBlock().isLiquid()) {
            taskContext.cancel();

            final var carrier = this.createCarrier(predicted);
            fishHook.setInvulnerable(true);
            fishHook.setFireTicks(0);
            new PlayerStartFishingEvent(
                    event,
                    carrier,
                    fishHook.getMinWaitTime(),
                    fishHook.getMaxWaitTime()
            ).callEvent();
        }
    }

    private ArmorStand createCarrier(@NotNull Location targetLocation) {
        final Location loc = targetLocation.clone();
        final double surfaceY = this.calculateLiquidSurfaceY(loc);
        loc.setY(surfaceY);

        final ArmorStand as = loc.getWorld().spawn(loc, ArmorStand.class, stand -> {
            stand.setInvisible(true);
            stand.setPersistent(false);
            stand.setRemoveWhenFarAway(false);
            stand.setGravity(false);
            stand.setMarker(true);
            stand.setInvulnerable(true);
            stand.setSmall(true);
        });

        as.setFireTicks(0);
        as.addPassenger(fishHook);
        return as;
    }

    private double calculateLiquidSurfaceY(@NotNull Location location) {
        final Location check = location.clone();

        while (check.getBlock().getType() == Material.LAVA)
            check.add(0, 1, 0);

        final var type = check.getBlock().getType();
        if (type == Material.LAVA)
            return check.getBlockY() + 0.1;
        else if (type == Material.WATER)
            return check.getBlockY() + 1;

        return check.getBlockY();
    }
}
