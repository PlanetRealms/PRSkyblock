package gg.mylittleplanet.skyblock.player.pet.skin.ability.impl.smelt;

import gg.mylittleplanet.skyblock.player.pet.skin.ability.PetSkinAbility;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;

@Getter
public class SmeltAbility extends PetSkinAbility {
    private final @NotNull Type @NotNull [] types;

    public SmeltAbility(float chance, @NotNull Type @NotNull [] types) {
        super(chance);
        this.types = types;
    }

    @Override
    public boolean isSimilar(@NotNull PetSkinAbility ability) {
        return ability instanceof SmeltAbility;
    }

    public enum Type {
        BLOCK_DROPS,
        ENTITY_DROPS
    }
}
