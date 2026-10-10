package com.planetrealms.skyblock.planet.border;

import com.planetrealms.protocol.annotation.PRListener;
import com.planetrealms.skyblock.planet.PlanetInstance;
import com.planetrealms.skyblock.planet.PlanetManager;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.world.ChunkLoadEvent;
import org.bukkit.event.world.ChunkUnloadEvent;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

/**
 * Maintains the visual border when chunks are loaded or unloaded.
 * No movement-event processing or forced chunk loading is required.
 */
@PRListener
public class PlanetBorderDisplayListener implements Listener {
    private final PlanetManager planetManager = INSTANCE.getPlanetManager();

    @EventHandler(priority = EventPriority.MONITOR)
    private void onChunkLoad(ChunkLoadEvent event) {
        final PlanetInstance planet = this.planetManager.getInstanceFromWorld(event.getWorld().getName());
        if (planet == null) return;

        final PlanetBorderDisplayRenderer renderer = planet.getBorderDisplayRenderer();
        if (renderer != null)
            renderer.spawnChunk(event.getChunk().getX(), event.getChunk().getZ());
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    private void onChunkUnload(ChunkUnloadEvent event) {
        final PlanetInstance planet = this.planetManager.getInstanceFromWorld(event.getWorld().getName());
        if (planet == null) return;

        final PlanetBorderDisplayRenderer renderer = planet.getBorderDisplayRenderer();
        if (renderer != null)
            renderer.removeChunk(event.getChunk().getX(), event.getChunk().getZ());
    }
}
