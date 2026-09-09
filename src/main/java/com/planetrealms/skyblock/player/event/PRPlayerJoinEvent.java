package com.planetrealms.skyblock.player.event;

import com.planetrealms.skyblock.player.PRPlayer;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;

/**
 * Event called when an PRPlayer's data is loaded on player join.
 * Event is called sync!
 */
@Getter
public class PRPlayerJoinEvent extends PRPlayerEvent {

    public PRPlayerJoinEvent(@NotNull PRPlayer prPlayer) {
        super(prPlayer);
    }
}
