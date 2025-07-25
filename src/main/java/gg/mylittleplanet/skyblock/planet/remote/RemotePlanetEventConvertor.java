package gg.mylittleplanet.skyblock.planet.remote;

import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.skyblock.annotation.MLPListener;
import gg.mylittleplanet.skyblock.message_queue.RemoteEventBus;
import gg.mylittleplanet.skyblock.planet.event.PlanetCreateEvent;
import gg.mylittleplanet.skyblock.planet.event.PlanetLoadEvent;
import gg.mylittleplanet.skyblock.planet.event.PlanetShutdownEvent;
import gg.mylittleplanet.skyblock.planet.remote.event.RemotePlanetCreateEvent;
import gg.mylittleplanet.skyblock.planet.remote.event.RemotePlanetLoadEvent;
import gg.mylittleplanet.skyblock.planet.remote.event.RemotePlanetShutdownEvent;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;

import static org.bukkit.event.EventPriority.*;

/**
 * Converts local planet events to remote planet events.
 * This is used to notify other servers about planet creation, loading, shutdown, etc.
 */
@MLPListener
public class RemotePlanetEventConvertor implements Listener {
    private final RemoteEventBus remoteEventBus = MLPSkyblock.INSTANCE.getRemoteEventBus();

    @EventHandler(ignoreCancelled = true, priority = MONITOR)
    private void onPlanetCreate(PlanetCreateEvent event) {
        System.out.println("LOCAL PLANET CREATE EVENT: " + event.getPlanetInstance().getPlanetData().getPlanetId());
        remoteEventBus.post(new RemotePlanetCreateEvent(RemotePlanetData.of(event.getPlanetInstance())));
    }

    @EventHandler(ignoreCancelled = true, priority = MONITOR)
    private void onPlanetLoad(PlanetLoadEvent event) {
        System.out.println("LOCAL PLANET LOAD EVENT: " + event.getPlanetInstance().getPlanetData().getPlanetId());
        remoteEventBus.post(new RemotePlanetLoadEvent(RemotePlanetData.of(event.getPlanetInstance())));
    }

    @EventHandler(ignoreCancelled = true, priority = MONITOR)
    private void onPlanetShutdown(PlanetShutdownEvent event) {
        remoteEventBus.post(new RemotePlanetShutdownEvent(RemotePlanetData.of(event.getPlanetInstance())));
    }
}
