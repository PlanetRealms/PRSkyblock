package gg.mylittleplanet.skyblock.server.remote;

import gg.mylittleplanet.skyblock.config.MLPConfig;
import org.jetbrains.annotations.NotNull;

public record RemoteServerData(@NotNull String serverId, boolean hostMode) {

    public static @NotNull RemoteServerData build() {
        return new RemoteServerData(
                MLPConfig.SERVER_ID.get(),
                MLPConfig.CAN_HOST_PLANETS.get()
        );
    }
 }
