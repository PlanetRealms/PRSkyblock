package com.planetrealms.skyblock.booster.remote.event;

import com.planetrealms.skyblock.booster.Booster;
import com.planetrealms.skyblock.booster.remote.RemoteBoosterTarget;
import com.planetrealms.toolkit.message_queue.RemoteEvent;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

@Getter
@RequiredArgsConstructor
public class ForwardBoosterAddEvent extends RemoteEvent {
    private final @NotNull RemoteBoosterTarget boosterTarget;
    private final @Nullable UUID targetId;
    private final @NotNull Booster booster;
}
