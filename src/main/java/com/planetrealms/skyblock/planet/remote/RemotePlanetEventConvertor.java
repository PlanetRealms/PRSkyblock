package com.planetrealms.skyblock.planet.remote;

import com.planetrealms.protocol.communication.planet.PlanetLoadedNotification;
import com.planetrealms.protocol.annotation.PRListener;
import com.planetrealms.skyblock.planet.PlanetInstance;
import com.planetrealms.skyblock.planet.event.PlanetCreateEvent;
import com.planetrealms.skyblock.planet.event.PlanetLoadEvent;
import com.planetrealms.skyblock.planet.remote.communication.PlanetCreateNotification;
import com.planetrealms.skyblock.planet.remote.communication.PlanetLoadNotification;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;
import static org.bukkit.event.EventPriority.MONITOR;

/**
 * Converts local planet events to remote planet events.
 * This is used to notify other servers about planet creation, loading, shutdown, etc.
 */
@PRListener
public class RemotePlanetEventConvertor implements Listener {
    @EventHandler(ignoreCancelled = true, priority = MONITOR)
    private void onPlanetCreate(PlanetCreateEvent event) {
        final RemotePlanetData data = RemotePlanetData.of(event.getPlanetInstance());

        INSTANCE.getCommunicator().broadcast(new PlanetCreateNotification(data));
    }

    @EventHandler(ignoreCancelled = true, priority = MONITOR)
    private void onPlanetLoad(PlanetLoadEvent event) {
        final PlanetInstance instance = event.getPlanetInstance();
        final RemotePlanetData data = RemotePlanetData.of(instance);

        INSTANCE.getCommunicator().notifyProxy(new PlanetLoadedNotification(instance.getPlanetId(), data.toProtocolData()));
        INSTANCE.getCommunicator().broadcast(new PlanetLoadNotification(data));
    }
}
