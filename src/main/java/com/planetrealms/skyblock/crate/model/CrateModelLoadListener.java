package com.planetrealms.skyblock.crate.model;

import com.planetrealms.toolkit.task.TaskScheduler;
import com.planetrealms.toolkit.task.Tasks;
import com.ticxo.modelengine.api.events.ModelRegistrationEvent;
import com.ticxo.modelengine.api.generator.ModelGenerator;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.server.ServerLoadEvent;
import org.bukkit.event.world.WorldLoadEvent;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

public class CrateModelLoadListener implements Listener {
    private final CrateModelManager crateModelManager = INSTANCE.getCrateModelManager();
    private final TaskScheduler taskScheduler = INSTANCE.getTaskScheduler();
    private boolean serverLoaded;

    @EventHandler
    private void onServerLoad(ServerLoadEvent event) {
        if (event.getType() != ServerLoadEvent.LoadType.STARTUP)
            return;

        this.serverLoaded = true;
        this.crateModelManager.respawn();
    }

    @EventHandler
    private void onWorldLoad(WorldLoadEvent event) {
        if (this.serverLoaded)
            this.crateModelManager.spawnWorld(event.getWorld());
    }

    @EventHandler
    private void onModelRegistration(ModelRegistrationEvent event) {
        if (event.getPhase() != ModelGenerator.Phase.POST_IMPORT)
            return;

        // ModelEngine may import models after server startup.
        this.taskScheduler.schedule(Tasks.later(INSTANCE, 1L, _ -> this.crateModelManager.respawn()));
    }
}
