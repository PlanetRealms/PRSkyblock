package gg.mylittleplanet.skyblock.player.remote.forwarded;

import gg.mylittleplanet.skyblock.player.MLPPlayer;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.jetbrains.annotations.NotNull;

@RequiredArgsConstructor
@Getter
public abstract class ForwardedPlayerAction {

    private final @NotNull ForwardedActionType actionType;

    public abstract void handle(@NotNull MLPPlayer player);
}
