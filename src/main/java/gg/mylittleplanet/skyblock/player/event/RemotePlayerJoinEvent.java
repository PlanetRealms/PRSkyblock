package gg.mylittleplanet.skyblock.player.event;

import gg.mylittleplanet.skyblock.player.MLPPlayer;
import org.jetbrains.annotations.NotNull;

public class RemotePlayerJoinEvent extends RemotePlayerEvent {

    public RemotePlayerJoinEvent(@NotNull MLPPlayer player) {
        super(player);
    }
}
