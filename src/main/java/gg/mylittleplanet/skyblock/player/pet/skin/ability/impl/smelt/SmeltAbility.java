package gg.mylittleplanet.skyblock.player.pet.skin.ability.impl.smelt;

import gg.mylittleplanet.skyblock.player.pet.skin.ability.PetSkinAbility;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;

@Getter
public class SmeltAbility extends PetSkinAbility {
    private final @NotNull SmeltAbility.DropType dropType;

    public SmeltAbility(float chance, @NotNull SmeltAbility.DropType dropType) {
        super(chance);
        this.dropType = dropType;
    }

    @Override
    public boolean isSimilar(@NotNull PetSkinAbility other) {
        if (!(other instanceof SmeltAbility otherSmelt)) return false;
        return this.dropType == otherSmelt.dropType;
    }

    public enum DropType {
        BLOCK_DROPS,
        ENTITY_DROPS
    }
}
