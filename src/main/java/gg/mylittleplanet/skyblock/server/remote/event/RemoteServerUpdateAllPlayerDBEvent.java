package gg.mylittleplanet.skyblock.server.remote.event;

import com.google.common.collect.BiMap;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

@Getter
@RequiredArgsConstructor
public class RemoteServerUpdateAllPlayerDBEvent extends RemoteServerEvent {
    private final @NotNull BiMap<UUID, String> playerIdToNameMap;
}
