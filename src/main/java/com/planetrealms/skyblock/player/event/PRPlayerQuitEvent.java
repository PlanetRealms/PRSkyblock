package com.planetrealms.skyblock.player.event;

import com.planetrealms.skyblock.player.PRPlayer;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;

/**
 * Event called when an PRPlayer's data is unloaded. Event is called async!
 * @implNote The bukkit player instance can already be null at this point. Make sure to check for null
 * when using {@link PRPlayer#getOnlinePlayer()}.
 */
@Getter
public class PRPlayerQuitEvent extends PRPlayerEvent {
    private final boolean switchingServers;

    public PRPlayerQuitEvent(@NotNull PRPlayer prPlayer, boolean switchingServers) {
        super(prPlayer);
        this.switchingServers = switchingServers;
    }
}
