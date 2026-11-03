package com.planetrealms.skyblock.booster.remote.event;

import com.planetrealms.skyblock.booster.Booster;
import com.planetrealms.skyblock.booster.remote.ForwardBoosterTarget;
import com.planetrealms.skyblock.remote.event.ForwardEvent;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.jetbrains.annotations.NotNullByDefault;

import java.lang.reflect.Type;
import java.util.UUID;

@Getter
@RequiredArgsConstructor
@NotNullByDefault
public class ForwardBoosterAddEvent extends ForwardEvent<Boolean> {
    private final ForwardBoosterTarget boosterTarget;
    private final UUID targetId;
    private final Booster booster;

    @Override
    public Type getResponseType() {
        return Boolean.class;
    }
}
