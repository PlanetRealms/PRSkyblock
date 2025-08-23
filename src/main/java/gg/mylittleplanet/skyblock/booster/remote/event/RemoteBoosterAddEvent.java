package gg.mylittleplanet.skyblock.booster.remote.event;

import gg.mylittleplanet.skyblock.booster.Booster;
import gg.mylittleplanet.skyblock.booster.remote.RemoteBoosterTarget;
import gg.mylittleplanet.skyblock.message_queue.RemoteEvent;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

@Getter
@RequiredArgsConstructor
public class RemoteBoosterAddEvent extends RemoteEvent {
    private final @NotNull RemoteBoosterTarget boosterTarget;
    private final @Nullable UUID targetId;
    private final @NotNull Booster booster;
}
