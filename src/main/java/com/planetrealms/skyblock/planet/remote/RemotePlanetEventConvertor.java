package com.planetrealms.skyblock.planet.remote;

import com.planetrealms.protocol.event.planet.UpstreamPlanetLoadEvent;
import com.planetrealms.protocol.annotation.PRListener;
import com.planetrealms.skyblock.planet.PlanetInstance;
import com.planetrealms.skyblock.planet.event.PlanetCreateEvent;
import com.planetrealms.skyblock.planet.event.PlanetLoadEvent;
import com.planetrealms.skyblock.planet.remote.event.RemotePlanetCreateEvent;
import com.planetrealms.skyblock.planet.remote.event.RemotePlanetLoadEvent;
import com.planetrealms.toolkit.message_queue.RemoteEventBus;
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
    private final RemoteEventBus remoteEventBus = INSTANCE.getRemoteEventBus();

    @EventHandler(ignoreCancelled = true, priority = MONITOR)
    private void onPlanetCreate(PlanetCreateEvent event) {
        final RemotePlanetData data = RemotePlanetData.of(event.getPlanetInstance());

        remoteEventBus.post(new RemotePlanetCreateEvent(data));
    }

    @EventHandler(ignoreCancelled = true, priority = MONITOR)
    private void onPlanetLoad(PlanetLoadEvent event) {
        final PlanetInstance instance = event.getPlanetInstance();
        final RemotePlanetData data = RemotePlanetData.of(instance);

        INSTANCE.getProxyEventBus().postToUpstream(new UpstreamPlanetLoadEvent(instance.getPlanetId(), data.toProtocolData()));
        remoteEventBus.post(new RemotePlanetLoadEvent(data));
    }
}
