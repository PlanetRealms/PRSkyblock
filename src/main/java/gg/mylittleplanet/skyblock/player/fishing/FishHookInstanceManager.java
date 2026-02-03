package gg.mylittleplanet.skyblock.player.fishing;

import gg.mylittleplanet.commons.data.DataMapManager;
import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.toolkit.task.Tasks;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

public class FishHookInstanceManager extends DataMapManager<UUID, FishHookInstance> {

    {
        MLPSkyblock.INSTANCE.getTaskScheduler().schedule(Tasks.timer(MLPSkyblock.INSTANCE, 20, 20, ctx ->
                System.out.println(
                        this.getValues().stream()
                                .map(hookInstance -> "HOOK TASKS = " + hookInstance.getTaskScheduler().getRunningTasks().size())
                                .toList()
                )
        ));
    }

    @Override
    public boolean remove(@NotNull UUID key) {
        if (this.has(key)) {
            final var hookInstance = this.get(key);
            hookInstance.killHook();
            System.out.println("HOOK REMOVE TASKS = " + this.get(key).getTaskScheduler().getRunningTasks().stream()
                    .map(task -> task.getTask().getClass().getSimpleName())
                    .toList()
            );
        } else {
            System.out.println("HOOK REMOVE: key not found");
        }
        return super.remove(key);
    }
}
