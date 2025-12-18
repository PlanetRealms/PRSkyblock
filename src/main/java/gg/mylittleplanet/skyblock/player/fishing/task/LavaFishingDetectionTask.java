package gg.mylittleplanet.skyblock.player.fishing.task;

import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.skyblock.player.fishing.event.PlayerStartLavaFishingEvent;
import gg.mylittleplanet.skyblock.player.fishing.event.PlayerThrowFishingHookEvent;
import gg.mylittleplanet.toolkit.task.*;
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
            System.out.println("BEFORE TASK LOC = " + fishHook.getLocation());
            taskScheduler.schedule(Tasks.sync(MLPSkyblock.INSTANCE, ctx ->
                new PlayerStartLavaFishingEvent(event).callEvent()
            ));
        }
    }
}
