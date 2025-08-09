package gg.mylittleplanet.skyblock.player.remote.event;

import com.google.common.collect.BiMap;
import gg.mylittleplanet.skyblock.player.remote.RemotePlayerData;
import gg.mylittleplanet.skyblock.server.remote.event.RemoteServerEvent;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

/**
 * Event triggered to synchronize all players' data from one server to another.
 * This is done because the remote server might've loaded later when some servers were already running
 * with their own players and the remote server needs to know about them.
 * So this event basically sends that data over to the remote server.
 */
@Getter
@RequiredArgsConstructor
public class RemoteServerUpdateOnlinePlayersDBEvent extends RemoteServerEvent {
    private final @NotNull BiMap<UUID, RemotePlayerData> playerIdToDataMap;
}
