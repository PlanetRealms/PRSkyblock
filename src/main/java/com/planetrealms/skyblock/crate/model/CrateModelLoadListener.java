package com.planetrealms.skyblock.crate.model;

import com.planetrealms.protocol.annotation.PRListener;
import com.planetrealms.toolkit.task.TaskScheduler;
import com.planetrealms.toolkit.task.Tasks;
import com.ticxo.modelengine.api.events.ModelRegistrationEvent;
import com.ticxo.modelengine.api.generator.ModelGenerator;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@PRListener
public class CrateModelLoadListener implements Listener {
    private final CrateModelManager crateModelManager = INSTANCE.getCrateModelManager();
    private final TaskScheduler taskScheduler = INSTANCE.getTaskScheduler();

    @EventHandler
    private void onModelRegistration(ModelRegistrationEvent event) {
        if (event.getPhase() != ModelGenerator.Phase.POST_IMPORT)
            return;

        // ModelEngine may import models after ServerLoadEvent; spawn when blueprints exist.
        this.taskScheduler.schedule(Tasks.later(INSTANCE, 1L, _ -> crateModelManager.respawn()));
    }
}
