package gg.mylittleplanet.skyblock.planet.listener;

import gg.mylittleplanet.protocol.event.planet.UpstreamPlanetShutdownEvent;
import gg.mylittleplanet.protocol.event.planet.UpstreamPlanetUpdateEvent;
import gg.mylittleplanet.protocol.annotation.MLPListener;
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
        INSTANCE.getProxyEventBus().postToUpstream(new UpstreamPlanetShutdownEvent(planetId));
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

        INSTANCE.getProxyEventBus().postToUpstream(new UpstreamPlanetUpdateEvent(
                planetId,
                RemotePlanetData.of(instance).toProtocolData()
        ));
    }
}
