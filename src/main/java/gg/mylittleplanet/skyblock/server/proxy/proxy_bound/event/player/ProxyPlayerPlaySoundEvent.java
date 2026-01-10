package gg.mylittleplanet.skyblock.server.proxy.proxy_bound.event.player;

import gg.mylittleplanet.protocol.sound.MLPSound;
import gg.mylittleplanet.skyblock.annotation.MLPProxyEvent;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

@Getter
@MLPProxyEvent("player_play_sound")
public class ProxyPlayerPlaySoundEvent extends ProxyPlayerEvent {
    private final @NotNull MLPSound sound;

    public ProxyPlayerPlaySoundEvent(@NotNull UUID playerId, @NotNull MLPSound sound) {
        super(playerId);
        this.sound = sound;
    }
}
