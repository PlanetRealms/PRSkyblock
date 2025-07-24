package gg.mylittleplanet.skyblock.player.remote.event;

import com.google.common.collect.BiMap;
import gg.mylittleplanet.skyblock.server.remote.event.RemoteServerEvent;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

@Getter
@RequiredArgsConstructor
public class RemoteServerUpdateAllPlayersDBEvent extends RemoteServerEvent {
    private final @NotNull BiMap<UUID, String> playerIdToNameMap;
}
