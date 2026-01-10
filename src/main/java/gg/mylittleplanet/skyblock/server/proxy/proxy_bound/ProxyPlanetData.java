package gg.mylittleplanet.skyblock.server.proxy.proxy_bound;

import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetData;
import org.jetbrains.annotations.NotNull;

import java.util.Set;
import java.util.UUID;

public record ProxyPlanetData(@NotNull UUID planetId,
                              @NotNull Set<@NotNull UUID> planetMembers) {

    public static @NotNull ProxyPlanetData from(@NotNull RemotePlanetData data) {
        return new ProxyPlanetData(
                data.getPlanetId(),
                data.getMembersUUIDs(true)
        );
    }
}
