package gg.mylittleplanet.skyblock.ability.impl.smelt;

import gg.mylittleplanet.skyblock.ability.Ability;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;

@Getter
public class SmeltAbility extends Ability {
    private final @NotNull SmeltAbility.DropType dropType;

    public SmeltAbility(float chance, @NotNull SmeltAbility.DropType dropType) {
        super(chance);
        this.dropType = dropType;
    }

    @Override
    public boolean isSameAs(@NotNull Ability other) {
        if (!(other instanceof SmeltAbility otherSmelt)) return false;
        return this.dropType == otherSmelt.dropType;
    }

    public enum DropType {
        BLOCK,
        ENTITY,
        FISHING
    }
}
