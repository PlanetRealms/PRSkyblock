package gg.mylittleplanet.skyblock.player.fishing.task;

import gg.mylittleplanet.skyblock.player.fishing.event.PlayerStartLavaFishingEvent;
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

public class LavaFishingDetectionTask extends AbstractTask {
    private final @NotNull PlayerThrowFishingHookEvent event;
    private final FishHook fishHook;

    public LavaFishingDetectionTask(@NotNull JavaPlugin plugin, @NotNull PlayerThrowFishingHookEvent event) {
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
        if (!fishHook.isValid()) {
            taskContext.cancel();
            return;
        }

        Location current = fishHook.getLocation();
        Vector vel = fishHook.getVelocity();

        // Only when moving downwards
        if (vel.getY() >= 0) return;

        double maxDistance = vel.length();
        if (maxDistance == 0) return;

        Vector dir = vel.clone().normalize();

        var world = current.getWorld();
        var result = world.rayTraceBlocks(
                current,
                dir,
                maxDistance,
                org.bukkit.FluidCollisionMode.SOURCE_ONLY,
                true
        );

        if (result == null) return;

        var hitPos = result.getHitPosition();
        Location hitLoc = new Location(world, hitPos.getX(), hitPos.getY(), hitPos.getZ());

        // Make sure we actually hit lava
        if (hitLoc.getBlock().getType() != Material.LAVA) return;

        // We are *entering* lava this tick -> start lava fishing
        taskContext.cancel();
        System.out.println("RUN LAVA FISHING EVENT");

        // Use hit position X/Z, only adjust Y to surface
        Location snapBase = hitLoc.clone();

        ArmorStand carrier = this.createCarrier(snapBase);

        fishHook.setVelocity(new Vector(0, 0, 0));
        fishHook.setInvulnerable(true);
        fishHook.setFireTicks(0);

        new PlayerStartLavaFishingEvent(event, carrier).callEvent();
    }



    private ArmorStand createCarrier(@NotNull Location targetLocation) {
        final Location loc = targetLocation.clone();
        final double surfaceY = this.calculateLavaSurfaceY(loc);
        loc.setY(surfaceY);
        System.out.println("CARRIER LOC = " + loc);

        final ArmorStand as = loc.getWorld().spawn(loc, ArmorStand.class, stand -> {
            stand.setInvisible(true);
            stand.setGravity(false);
            stand.setMarker(true);
            stand.setInvulnerable(true);
            stand.setSmall(true);
        });

        as.setFireTicks(0);
        as.addPassenger(fishHook);
        return as;
    }

    private double calculateLavaSurfaceY(@NotNull Location location) {
        final Location check = location.clone();

        while (check.getBlock().getType() == Material.LAVA)
            check.add(0, 1, 0);

        return check.getBlockY() + 0.1;
    }
}
