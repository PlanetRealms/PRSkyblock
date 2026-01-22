package gg.mylittleplanet.skyblock.server.remote;

import com.google.common.collect.BiMap;
import gg.mylittleplanet.commons.data.DataMapManager;
import gg.mylittleplanet.protocol.server.ProtocolServerData;
import gg.mylittleplanet.protocol.server.ProtocolServerType;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import gg.mylittleplanet.skyblock.player.remote.RemotePlayerData;
import org.jetbrains.annotations.NotNull;

import java.util.Comparator;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

public class RemoteServerManager extends DataMapManager<String, ProtocolServerData> {

    public @NotNull Optional<@NotNull ProtocolServerData> findHostModeServer(boolean includeLocal) {
        if (includeLocal && INSTANCE.getServerType().isHostMode())
            return Optional.of(ProtocolServerData.build());

        final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();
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
