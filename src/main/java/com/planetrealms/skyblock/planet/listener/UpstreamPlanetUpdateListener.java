package com.planetrealms.skyblock.planet.listener;

import com.planetrealms.protocol.communication.planet.PlanetShutdownNotification;
import com.planetrealms.protocol.communication.planet.PlanetUpdatedNotification;
import com.planetrealms.skyblock.planet.PlanetInstance;
import com.planetrealms.skyblock.planet.PlanetManager;
import com.planetrealms.protocol.annotation.PRListener;
import com.planetrealms.skyblock.planet.member.event.PlanetMemberAddEvent;
import com.planetrealms.skyblock.planet.event.PlanetShutdownEvent;
import com.planetrealms.skyblock.planet.member.event.PlanetMemberEvent;
import com.planetrealms.skyblock.planet.member.event.PlanetMemberRemoveEvent;
import com.planetrealms.skyblock.planet.remote.RemotePlanetData;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@PRListener
public class UpstreamPlanetUpdateListener implements Listener {
    private final PlanetManager planetManager = INSTANCE.getPlanetManager();
    @EventHandler
    public void onPlanetShutdown(PlanetShutdownEvent event) {
        final UUID planetId = event.getPlanetInstance().getPlanetId();
        INSTANCE.getCommunicator().notifyProxy(new PlanetShutdownNotification(planetId));
    }

    @EventHandler
    public void onPlanetMemberAdd(PlanetMemberAddEvent event) {
        final PlanetInstance instance = event.getPlanetInstance();
        instance.addOnlineMember(event.getPlayerId());
        this.updateMembers(event);
    }

    @EventHandler
    public void onPlanetMemberRemove(PlanetMemberRemoveEvent event) {
        final PlanetInstance instance = event.getPlanetInstance();
        instance.removeOnlineMember(event.getPlayerId());
        this.updateMembers(event);
    }

    private void updateMembers(@NotNull PlanetMemberEvent event) {
        final PlanetInstance instance = event.getPlanetInstance();
        final UUID planetId = instance.getPlanetId();

        INSTANCE.getCommunicator().notifyProxy(new PlanetUpdatedNotification(
                planetId,
                RemotePlanetData.of(instance).toProtocolData()
        ));
    }
}
