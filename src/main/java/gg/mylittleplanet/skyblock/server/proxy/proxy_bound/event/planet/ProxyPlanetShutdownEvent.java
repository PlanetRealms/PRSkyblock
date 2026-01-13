package gg.mylittleplanet.skyblock.server.proxy.proxy_bound.event.planet;

import gg.mylittleplanet.skyblock.annotation.MLPProxyEvent;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

/**
 * Event sent by subservers when a planet is unloaded.
 */
@MLPProxyEvent("planet_shutdown")
public class UpstreamPlanetShutdownEvent extends ProxyPlanetEvent {

    public UpstreamPlanetShutdownEvent(@NotNull UUID planetId) {
        super(planetId);
    }
}
