package gg.mylittleplanet.skyblock.server.proxy.proxy_bound.event.planet;

import org.jetbrains.annotations.NotNull;

import java.util.UUID;

/**
 * Event sent by subservers when a planet is unloaded.
 */
public class UpstreamPlanetShutdownEvent extends ProxyPlanetEvent {

    public UpstreamPlanetShutdownEvent(@NotNull UUID planetId) {
        super(planetId);
    }
}
