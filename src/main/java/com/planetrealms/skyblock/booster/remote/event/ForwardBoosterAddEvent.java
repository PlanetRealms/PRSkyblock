package com.planetrealms.skyblock.booster.remote.event;

import com.planetrealms.skyblock.booster.Booster;
import com.planetrealms.skyblock.booster.remote.ForwardBoosterTarget;
import com.planetrealms.skyblock.remote.event.ForwardEvent;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

@Getter
@RequiredArgsConstructor
public class ForwardBoosterAddEvent extends ForwardEvent {
    private final @NotNull ForwardBoosterTarget boosterTarget;
    private final @Nullable UUID targetId;
    private final @NotNull Booster booster;
}
