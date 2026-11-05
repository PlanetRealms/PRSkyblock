package com.planetrealms.skyblock.booster.remote.communication;

import com.planetrealms.skyblock.booster.remote.BoosterTarget;
import com.planetrealms.skyblock.remote.communication.SkyblockForwardRequest;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.jetbrains.annotations.NotNullByDefault;

import java.lang.reflect.Type;
import java.util.UUID;

@Getter
@RequiredArgsConstructor
@NotNullByDefault
public class BoosterRemoveRequest extends SkyblockForwardRequest<Boolean> {
    private final BoosterTarget boosterTarget;
    private final UUID targetId;
    private final UUID boosterId;

    @Override
    public Type getResponseType() {
        return Boolean.class;
    }
}
