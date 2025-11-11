package gg.mylittleplanet.skyblock.ability.impl.smelt;

import gg.mylittleplanet.skyblock.ability.BaseAbility;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;

@Getter
public class SmeltAbility extends BaseAbility {
    private final @NotNull SmeltAbility.DropType dropType;

    public SmeltAbility(float chance, @NotNull SmeltAbility.DropType dropType) {
        super(chance);
        this.dropType = dropType;
    }

    @Override
    public boolean isSameAs(@NotNull BaseAbility other) {
        if (!(other instanceof SmeltAbility otherSmelt)) return false;
        return this.dropType == otherSmelt.dropType;
    }

    public enum DropType {
        BLOCK_DROPS,
        ENTITY_DROPS
    }
}
