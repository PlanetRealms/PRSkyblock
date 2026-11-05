package com.planetrealms.skyblock.booster.remote.communication;

import com.planetrealms.protocol.booster.ProtocolBooster;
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
public class BoosterAddRequest extends SkyblockForwardRequest<Boolean> {
    private final BoosterTarget boosterTarget;
    private final UUID targetId;
    private final ProtocolBooster booster;

    @Override
    public Type getResponseType() {
        return Boolean.class;
    }
}
