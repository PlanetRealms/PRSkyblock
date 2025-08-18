package gg.mylittleplanet.skyblock.boosters.remote.events;

import gg.mylittleplanet.skyblock.boosters.Booster;
import gg.mylittleplanet.skyblock.boosters.remote.RemoteBoosterTarget;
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
