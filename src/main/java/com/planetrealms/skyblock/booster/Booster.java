package com.planetrealms.skyblock.booster;

import com.planetrealms.morphia.annotations.Entity;
import com.planetrealms.morphia.annotations.Id;
import com.planetrealms.protocol.booster.ProtocolBooster;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

@AllArgsConstructor
@Data
@Entity(value = "boosters", useDiscriminator = false)
@NoArgsConstructor(access = AccessLevel.PUBLIC)
public class Booster {
    @Id
    private @NotNull UUID uuid;
    private @NotNull BoosterType type;
    private float multiplier;
    private long startTime;
    private long expireTime;

    public ProtocolBooster toProtocol() {
        return new ProtocolBooster(this.uuid, this.type.name(), this.multiplier, this.startTime, this.expireTime);
    }

    public static Booster fromProtocol(ProtocolBooster data) {
        return new Booster(data.uuid(), BoosterType.valueOf(data.type()),
                data.multiplier(), data.startTime(), data.expireTime());
    }

    public boolean isPermanent() {
        return this.expireTime == -1;
    }

}
