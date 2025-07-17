package gg.mylittleplanet.skyblock.player.event;

import gg.mylittleplanet.skyblock.player.MLPPlayer;
import org.jetbrains.annotations.NotNull;

public class RemotePlayerQuitEvent extends RemotePlayerEvent {

    public RemotePlayerQuitEvent(@NotNull MLPPlayer player) {
        super(player);
    }
}
