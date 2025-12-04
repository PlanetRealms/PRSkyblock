package gg.mylittleplanet.skyblock.server.remote;

import gg.mylittleplanet.skyblock.config.MLPConfig;
import org.jetbrains.annotations.NotNull;

public record RemoteServerData(@NotNull String serverId,
                               @NotNull RemoteServerType serverType) {

    public static @NotNull RemoteServerData build() {
        return new RemoteServerData(
                MLPConfig.SERVER_ID.get(),
                MLPConfig.SERVER_TYPE.get()
        );
    }
 }
