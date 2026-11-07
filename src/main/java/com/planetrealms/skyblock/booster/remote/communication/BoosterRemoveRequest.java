package com.planetrealms.skyblock.booster.remote.communication;

import com.planetrealms.protocol.communication.ForwardRequest;
import com.planetrealms.skyblock.booster.remote.BoosterTarget;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.jetbrains.annotations.NotNullByDefault;

import java.lang.reflect.Type;
import java.util.UUID;

@Getter
@RequiredArgsConstructor
@NotNullByDefault
public class BoosterRemoveRequest extends ForwardRequest<Boolean> {
    private final BoosterTarget boosterTarget;
    private final UUID targetId;
    private final UUID boosterId;

    @Override
    public Type getResponseType() {
        return Boolean.class;
    }
}
