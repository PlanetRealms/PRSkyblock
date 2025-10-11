package gg.mylittleplanet.skyblock.server.remote;

import com.google.common.collect.BiMap;
import gg.mylittleplanet.commons.data.DataMapManager;
import gg.mylittleplanet.commons.utils.ColorUtils;
import gg.mylittleplanet.skyblock.config.MLPMessages;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import gg.mylittleplanet.skyblock.player.remote.RemotePlayerData;
import gg.mylittleplanet.skyblock.player.remote.forwarded.ForwardedPlayerAction;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.*;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

public class RemoteServerManager extends DataMapManager<String, RemoteServerData> {

    private final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();

    public Optional<RemoteServerData> findHostModeServer() {
        final List<RemoteServerData> available = new ArrayList<>(this.getValues()
                .stream()
                .filter(RemoteServerData::hostMode)
                .toList());
        if (available.isEmpty()) return Optional.empty();

        final Map<String, BiMap<UUID, RemotePlayerData>> onlinePlayers = this.playerManager.getOnlinePlayers(false);
        available.sort(Comparator.comparingInt(serverData -> onlinePlayers.get(serverData.serverId()).size()));

        return Optional.of(available.getFirst());
    }

    public void forwardPlayerAction(@NotNull Player player, @NotNull ForwardedPlayerAction action) {
        final Optional<RemoteServerData> server = this.findHostModeServer();
        if (server.isEmpty()) {
            player.sendMessage(ColorUtils.color(MLPMessages.NO_SERVER_FOUND.get()));
            return;
        }

        final MLPPlayer mlpPlayer = INSTANCE.getPlayerManager().getFromCache(player.getUniqueId());
        mlpPlayer.setForwardedPlayerAction(action); // sets the requested action

        INSTANCE.getPluginMessagingChannel().sendToServer(player, server.get().serverId());
    }
}
