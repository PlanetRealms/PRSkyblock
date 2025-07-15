package gg.mylittleplanet.skyblock.planet.remote;

import com.destroystokyo.paper.event.player.PlayerJumpEvent;
import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.skyblock.annotation.MLPListener;
import gg.mylittleplanet.skyblock.message_queue.RemoteEventBus;
import gg.mylittleplanet.skyblock.planet.event.PlanetLoadEvent;
import gg.mylittleplanet.skyblock.planet.event.PlanetShutdownEvent;
import gg.mylittleplanet.skyblock.planet.remote.event.RemotePlanetLoadEvent;
import gg.mylittleplanet.skyblock.planet.remote.event.RemotePlanetShutdownEvent;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;

import static org.bukkit.event.EventPriority.*;

@MLPListener
public class RemoteEventConvertor implements Listener {
    private final RemoteEventBus remoteEventBus = MLPSkyblock.INSTANCE.getRemoteEventBus();

    @EventHandler(ignoreCancelled = true, priority = MONITOR)
    private void onPlayerJump(PlayerJumpEvent event) {
        System.out.println("PLAYER JUMP EVENT");
    }

    @EventHandler(ignoreCancelled = true, priority = MONITOR)
    private void onPlanetLoad(PlanetLoadEvent event) {
        System.out.println("PLANET LOAD EVENT SENT TO REMOTE");
        remoteEventBus.post(new RemotePlanetLoadEvent(RemotePlanetData.of(event.getPlanetInstance())));
    }

    @EventHandler(ignoreCancelled = true, priority = MONITOR)
    private void onPlanetShutdown(PlanetShutdownEvent event) {
        System.out.println("PLANET SHUTDOWN EVENT SENT TO REMOTE");
        remoteEventBus.post(new RemotePlanetShutdownEvent(RemotePlanetData.of(event.getPlanetInstance())));
    }
}
