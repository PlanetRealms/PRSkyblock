package com.planetrealms.skyblock.crate.model;

import com.planetrealms.toolkit.task.TaskScheduler;
import com.planetrealms.toolkit.task.Tasks;
import com.ticxo.modelengine.api.events.ModelRegistrationEvent;
import com.ticxo.modelengine.api.generator.ModelGenerator;
import org.bukkit.Bukkit;
import org.bukkit.Chunk;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.server.ServerLoadEvent;
import org.bukkit.event.world.ChunkLoadEvent;
import org.bukkit.event.world.ChunkUnloadEvent;

import java.util.concurrent.atomic.AtomicBoolean;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

public class CrateModelLoadListener implements Listener {
    private final CrateModelManager crateModelManager = INSTANCE.getCrateModelManager();
    private final TaskScheduler taskScheduler = INSTANCE.getTaskScheduler();
    private final AtomicBoolean respawnScheduled = new AtomicBoolean();
    private boolean firstPlayerJoined;

    @EventHandler
    private void onServerLoad(ServerLoadEvent event) {
        if (event.getType() == ServerLoadEvent.LoadType.STARTUP)
            this.scheduleRespawn();
    }

    @EventHandler
    private void onModelRegistration(ModelRegistrationEvent event) {
        if (event.getPhase() == ModelGenerator.Phase.FINISHED)
            this.scheduleRespawn();
    }

    @EventHandler
    private void onChunkLoad(ChunkLoadEvent event) {
        final Chunk chunk = event.getChunk();
        if (!this.crateModelManager.hasCrateInChunk(chunk.getWorld(), chunk.getX(), chunk.getZ()))
            return;

        // Spawn after the chunk is fully loaded, not during its load callback.
        this.taskScheduler.schedule(Tasks.later(
                INSTANCE,
                1L,
                _ -> this.crateModelManager.spawnLoadedChunk(chunk.getWorld(), chunk.getX(), chunk.getZ())
        ));
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    private void onChunkUnload(ChunkUnloadEvent event) {
        final Chunk chunk = event.getChunk();
        this.crateModelManager.unloadChunk(chunk.getWorld(), chunk.getX(), chunk.getZ());
    }

    @EventHandler
    private void onPlayerJoin(PlayerJoinEvent event) {
        if (this.firstPlayerJoined)
            return;

        // Ensure ModelEngine models are created after the first player starts tracking entities.
        this.firstPlayerJoined = true;
        this.taskScheduler.schedule(Tasks.later(INSTANCE, 20L, _ -> {
            if (!Bukkit.getOnlinePlayers().isEmpty())
                this.crateModelManager.respawn();
        }));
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
