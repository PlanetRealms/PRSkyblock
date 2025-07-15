package gg.mylittleplanet.skyblock.planet.remote;

import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.skyblock.annotation.MLPListener;
import gg.mylittleplanet.skyblock.message_queue.RemoteEventBus;
import gg.mylittleplanet.skyblock.planet.event.PlanetLoadEvent;
import gg.mylittleplanet.skyblock.planet.event.PlanetShutdownEvent;
import gg.mylittleplanet.skyblock.planet.event.remote.RemotePlanetLoadEvent;
import gg.mylittleplanet.skyblock.planet.event.remote.RemotePlanetShutdownEvent;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;

import static org.bukkit.event.EventPriority.*;

@MLPListener
public class RemoteEventConvertor implements Listener {
    private final RemoteEventBus remoteEventBus = MLPSkyblock.INSTANCE.getRemoteEventBus();

    @EventHandler(ignoreCancelled = true, priority = MONITOR)
    private void onPlanetLoad(PlanetLoadEvent event) {
        remoteEventBus.post(new RemotePlanetLoadEvent(event.getPlanetInstance().getPlanetData().getPlanetId()));
    }

    @EventHandler(ignoreCancelled = true, priority = MONITOR)
    private void onPlanetShutdown(PlanetShutdownEvent event) {
        remoteEventBus.post(new RemotePlanetShutdownEvent(event.getPlanetInstance().getPlanetData().getPlanetId()));
    }
}
