package gg.mylittleplanet.skyblock.planet.listener;

import gg.mylittleplanet.protocol.event.planet.UpstreamPlanetShutdownEvent;
import gg.mylittleplanet.protocol.event.planet.UpstreamPlanetUpdateEvent;
import gg.mylittleplanet.skyblock.annotation.MLPListener;
import gg.mylittleplanet.skyblock.planet.data.PlanetData;
import gg.mylittleplanet.skyblock.planet.member.event.PlanetMemberAddEvent;
import gg.mylittleplanet.skyblock.planet.event.PlanetShutdownEvent;
import gg.mylittleplanet.skyblock.planet.member.event.PlanetMemberEvent;
import gg.mylittleplanet.skyblock.planet.member.event.PlanetMemberRemoveEvent;
import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetData;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@MLPListener
public class UpstreamPlanetUpdateListener implements Listener {

    @EventHandler
    public void onPlanetShutdown(PlanetShutdownEvent event) {
        final UUID planetId = event.getPlanetInstance().getPlanetId();
        // FIXME there should be no reason so far for upstream events to be posted to all servers. Should be using postToUpstream method. Or at least I think so?
        INSTANCE.getProxyEventBus().post(new UpstreamPlanetShutdownEvent(planetId));
    }

    @EventHandler
    public void onPlanetMemberAdd(PlanetMemberAddEvent event) {
        this.updateMembers(event);
    }

    @EventHandler
    public void onPlanetMemberRemove(PlanetMemberRemoveEvent event) {
        this.updateMembers(event);
    }

    private void updateMembers(@NotNull PlanetMemberEvent event) {
        final PlanetData instance = event.getPlanetData();
        final UUID planetId = instance.getPlanetId();

        INSTANCE.getProxyEventBus().post(new UpstreamPlanetUpdateEvent(
                planetId,
                RemotePlanetData.of(instance).toProtocolData()
        ));
    }
}
