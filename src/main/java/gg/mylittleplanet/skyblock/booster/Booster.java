package gg.mylittleplanet.skyblock.booster;

import gg.mylittleplanet.morphia.annotations.Entity;
import gg.mylittleplanet.morphia.annotations.Id;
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

    public boolean isPermanent() {
        return this.expireTime == -1;
    }

}
