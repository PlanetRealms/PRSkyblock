package gg.mylittleplanet.skyblock.server.remote;

import org.jetbrains.annotations.NotNull;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

public record RemoteServerData(@NotNull String serverId,
                               @NotNull RemoteServerType serverType) {

    public static @NotNull RemoteServerData build() {
        return new RemoteServerData(
                INSTANCE.getServerId(),
                INSTANCE.getServerType()
        );
    }
 }
