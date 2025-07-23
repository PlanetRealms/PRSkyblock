package gg.mylittleplanet.skyblock.server.remote.event;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.jetbrains.annotations.NotNull;

@Getter
@RequiredArgsConstructor
public class RemoteServerUpdateAllPlayerDBEvent extends RemoteServerEvent {
    private final @NotNull String targetServerId;
}
