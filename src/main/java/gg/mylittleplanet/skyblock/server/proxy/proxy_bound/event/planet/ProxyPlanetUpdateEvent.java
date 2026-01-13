package gg.mylittleplanet.skyblock.server.proxy.proxy_bound.event.planet;

import gg.mylittleplanet.skyblock.annotation.MLPProxyEvent;
import gg.mylittleplanet.skyblock.server.proxy.proxy_bound.ProxyPlanetData;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

/**
 * Event sent by subservers when a planet is updated.
 */
@MLPProxyEvent("planet_update")
@Getter
public class UpstreamPlanetUpdateEvent extends ProxyPlanetEvent {
    private final @NotNull ProxyPlanetData planetData;

    public UpstreamPlanetUpdateEvent(@NotNull UUID planetId, @NotNull ProxyPlanetData planetData) {
        super(planetId);
        this.planetData = planetData;
    }
}
