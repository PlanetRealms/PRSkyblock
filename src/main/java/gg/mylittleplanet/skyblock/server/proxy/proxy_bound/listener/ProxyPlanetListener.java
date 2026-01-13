package gg.mylittleplanet.skyblock.server.proxy.proxy_bound.listener;

import gg.mylittleplanet.skyblock.annotation.MLPListener;
import gg.mylittleplanet.skyblock.planet.data.PlanetData;
import gg.mylittleplanet.skyblock.planet.member.event.PlanetMemberAddEvent;
import gg.mylittleplanet.skyblock.planet.event.PlanetShutdownEvent;
import gg.mylittleplanet.skyblock.planet.member.event.PlanetMemberEvent;
import gg.mylittleplanet.skyblock.planet.member.event.PlanetMemberRemoveEvent;
import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetData;
import gg.mylittleplanet.skyblock.server.proxy.proxy_bound.ProxyPlanetData;
import gg.mylittleplanet.skyblock.server.proxy.proxy_bound.event.planet.UpstreamPlanetShutdownEvent;
import gg.mylittleplanet.skyblock.server.proxy.proxy_bound.event.planet.UpstreamPlanetUpdateEvent;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@MLPListener
public class ProxyPlanetListener implements Listener {

    @EventHandler
    public void onPlanetShutdown(PlanetShutdownEvent event) {
        final UUID planetId = event.getPlanetInstance().getPlanetId();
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

        INSTANCE.getProxyEventBus().post(new UpstreamPlanetUpdateEvent(planetId, ProxyPlanetData.from(RemotePlanetData.of(instance))));
    }
}
