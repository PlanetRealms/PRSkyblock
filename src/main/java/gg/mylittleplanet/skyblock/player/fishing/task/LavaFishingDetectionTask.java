package gg.mylittleplanet.skyblock.player.fishing.task;

import gg.mylittleplanet.skyblock.player.fishing.event.PlayerStartLavaFishingEvent;
import gg.mylittleplanet.skyblock.player.fishing.event.PlayerThrowFishingHookEvent;
import gg.mylittleplanet.toolkit.task.AbstractTask;
import gg.mylittleplanet.toolkit.task.TaskConfiguration;
import gg.mylittleplanet.toolkit.task.TaskContext;
import org.bukkit.plugin.java.JavaPlugin;
import org.jetbrains.annotations.NotNull;

public class LavaFishingDetectionTask extends AbstractTask {
    private final @NotNull PlayerThrowFishingHookEvent event;

    public LavaFishingDetectionTask(@NotNull JavaPlugin plugin, @NotNull PlayerThrowFishingHookEvent event) {
        super(plugin);
        this.event = event;
    }

    @Override
    protected @NotNull TaskConfiguration createConfiguration() {
        return TaskConfiguration.builder()
                .continueCondition(event.getHook()::isValid)
                .interval(5L)
                .build();
    }

    @Override
    public void execute(@NotNull TaskContext taskContext) {
        final var hook = event.getHook();
        System.out.println("IS IN LAVA = " + hook.isInLava());
        if (hook.isInLava()) {
            taskContext.cancel();
            System.out.println("RUN LAVA FISHING EVENT");
            new PlayerStartLavaFishingEvent(event).callEvent();
        }
    }
}
