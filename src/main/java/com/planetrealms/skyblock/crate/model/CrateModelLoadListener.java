package com.planetrealms.skyblock.crate.model;

import com.planetrealms.toolkit.task.TaskScheduler;
import com.planetrealms.toolkit.task.Tasks;
import com.ticxo.modelengine.api.events.ModelRegistrationEvent;
import com.ticxo.modelengine.api.generator.ModelGenerator;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.server.ServerLoadEvent;

import java.util.concurrent.atomic.AtomicBoolean;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

public class CrateModelLoadListener implements Listener {
    private final CrateModelManager crateModelManager = INSTANCE.getCrateModelManager();
    private final TaskScheduler taskScheduler = INSTANCE.getTaskScheduler();
    private final AtomicBoolean respawnScheduled = new AtomicBoolean();

    @EventHandler
    private void onServerLoad(ServerLoadEvent event) {
        if (event.getType() != ServerLoadEvent.LoadType.STARTUP)
            return;

        this.scheduleRespawn();
    }

    @EventHandler
    private void onModelRegistration(ModelRegistrationEvent event) {
        if (event.getPhase() != ModelGenerator.Phase.FINISHED)
            return;

        this.scheduleRespawn();
    }

    private void scheduleRespawn() {
        if (!this.respawnScheduled.compareAndSet(false, true))
            return;

        this.taskScheduler.schedule(Tasks.later(INSTANCE, 1L, _ -> {
            this.respawnScheduled.set(false);
            this.crateModelManager.respawn();
        }));
    }
}
