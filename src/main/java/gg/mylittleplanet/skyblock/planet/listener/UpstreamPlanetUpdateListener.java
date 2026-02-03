package gg.mylittleplanet.skyblock.planet.listener;

import gg.mylittleplanet.protocol.event.planet.UpstreamPlanetShutdownEvent;
import gg.mylittleplanet.protocol.event.planet.UpstreamPlanetUpdateEvent;
import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.skyblock.planet.PlanetInstance;
import gg.mylittleplanet.skyblock.planet.PlanetManager;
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
    private final PlanetManager planetManager = INSTANCE.getPlanetManager();
    @EventHandler
    public void onPlanetShutdown(PlanetShutdownEvent event) {
        final UUID planetId = event.getPlanetInstance().getPlanetId();
        INSTANCE.getProxyEventBus().postToUpstream(new UpstreamPlanetShutdownEvent(planetId));
    }

    @EventHandler
    public void onPlanetMemberAdd(PlanetMemberAddEvent event) {
        final PlanetInstance instance = this.planetManager.get(event.getPlanetData().getPlanetId());
        if (instance == null) return;

        instance.addOnlineMember(event.getPlayerId());
        this.updateMembers(event);
    }

    @EventHandler
    public void onPlanetMemberRemove(PlanetMemberRemoveEvent event) {
        final PlanetInstance instance = this.planetManager.get(event.getPlanetData().getPlanetId());
        if (instance == null) return;

        instance.removeOnlineMember(event.getPlayerId());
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
