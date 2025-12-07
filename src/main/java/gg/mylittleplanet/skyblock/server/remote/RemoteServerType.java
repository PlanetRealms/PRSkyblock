package gg.mylittleplanet.skyblock.server.remote;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Getter
public enum RemoteServerType {
    LOBBY(false, true),
    PLANETS(true, false),
    NETHER(false, true);

    private final boolean hostMode;
    private final boolean teleportToSpawn;
}
