package gg.mylittleplanet.skyblock.player.fishing.task;

import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.skyblock.player.fishing.event.PlayerStartLavaFishingEvent;
import gg.mylittleplanet.skyblock.player.fishing.event.PlayerThrowFishingHookEvent;
import gg.mylittleplanet.toolkit.task.*;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.FishHook;
import org.bukkit.plugin.java.JavaPlugin;
import org.jetbrains.annotations.NotNull;

public class LavaFishingDetectionTask extends AbstractTask {
    private final TaskScheduler taskScheduler = MLPSkyblock.INSTANCE.getTaskScheduler();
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
                .async(true)
                .interval(1L)
                .build();
    }

    @Override
    public void execute(@NotNull TaskContext taskContext) {
        System.out.println("IS IN LAVA = " + fishHook.isInLava());
        if (fishHook.isInLava()) {
            taskContext.cancel();
            System.out.println("RUN LAVA FISHING EVENT");
            taskScheduler.schedule(Tasks.sync(MLPSkyblock.INSTANCE, ctx -> {
                final var carrier = this.createCarrier();
                fishHook.setInvulnerable(true);
                new PlayerStartLavaFishingEvent(event, carrier).callEvent();
            }));
        }
    }

    private ArmorStand createCarrier() {
        final Location loc = fishHook.getLocation();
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
