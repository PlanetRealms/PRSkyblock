package gg.mylittleplanet.skyblock.planet.remote.planet;

import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.skyblock.annotation.MLPListener;
import gg.mylittleplanet.skyblock.message_queue.RemoteEventBus;
import gg.mylittleplanet.skyblock.planet.event.PlanetLoadEvent;
import gg.mylittleplanet.skyblock.planet.event.PlanetShutdownEvent;
import gg.mylittleplanet.skyblock.planet.remote.planet.event.RemotePlanetLoadEvent;
import gg.mylittleplanet.skyblock.planet.remote.planet.event.RemotePlanetShutdownEvent;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;

import static org.bukkit.event.EventPriority.*;

@MLPListener
public class RemotePlanetEventConvertor implements Listener {
    private final RemoteEventBus remoteEventBus = MLPSkyblock.INSTANCE.getRemoteEventBus();

    @EventHandler(ignoreCancelled = true, priority = MONITOR)
    private void onPlanetLoad(PlanetLoadEvent event) {
        remoteEventBus.post(new RemotePlanetLoadEvent(RemotePlanetData.of(event.getPlanetInstance())));
    }

    @EventHandler(ignoreCancelled = true, priority = MONITOR)
    private void onPlanetShutdown(PlanetShutdownEvent event) {
        remoteEventBus.post(new RemotePlanetShutdownEvent(RemotePlanetData.of(event.getPlanetInstance())));
    }
}
