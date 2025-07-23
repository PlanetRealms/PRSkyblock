package gg.mylittleplanet.skyblock.server.remote.event;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.jetbrains.annotations.NotNull;

import java.util.Set;
import java.util.UUID;

@Getter
@RequiredArgsConstructor
public class RemoteServerStopEvent extends RemoteServerEvent {
    private final @NotNull Set<@NotNull UUID> onlinePlayers;
}
