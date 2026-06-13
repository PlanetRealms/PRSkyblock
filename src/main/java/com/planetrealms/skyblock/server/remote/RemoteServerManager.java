package com.planetrealms.skyblock.server.remote;

import com.google.common.collect.BiMap;
import com.planetrealms.commons.data.DataMapManager;
import com.planetrealms.protocol.server.ProtocolServerData;
import com.planetrealms.protocol.server.ProtocolServerType;
import com.planetrealms.skyblock.player.PRPlayerManager;
import com.planetrealms.skyblock.player.remote.RemotePlayerData;
import org.jetbrains.annotations.NotNull;

import java.util.Comparator;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

public class RemoteServerManager extends DataMapManager<String, ProtocolServerData> {

    public @NotNull Optional<@NotNull ProtocolServerData> findHostModeServer(boolean includeLocal) {
        if (includeLocal && INSTANCE.getServerType().isHostMode())
            return Optional.of(ProtocolServerData.build());

        final PRPlayerManager playerManager = INSTANCE.getPlayerManager();
        final Map<String, BiMap<UUID, RemotePlayerData>> onlinePlayers = playerManager.getOnlinePlayers(false);
        return this.getValues()
                .stream()
                .filter(serverData -> serverData.serverType().isHostMode())
                .min(Comparator.comparingInt(serverData -> {
                    final BiMap<UUID, RemotePlayerData> serverPlayers = onlinePlayers.get(serverData.serverId());
                    if (serverPlayers == null) return 0;

                    return serverPlayers.size();
                }));
    }

    public boolean isServerTypeAvailable(@NotNull ProtocolServerType serverType) {
        if (INSTANCE.getServerType() == serverType) return true;

        return this.getValues()
                .stream()
                .anyMatch(serverData -> serverData.serverType() == serverType);
    }
}
