package gg.mylittleplanet.skyblock.player.pet.skin.ability.impl.double_loot;

import gg.mylittleplanet.skyblock.loot.custom.LootActionType;
import gg.mylittleplanet.skyblock.player.pet.skin.ability.PetSkinAbility;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;

@Getter
public class DoubleLootAbility extends PetSkinAbility {

    private final @NotNull LootActionType actionType;
    public DoubleLootAbility(float chance, @NotNull LootActionType actionType) {
        super(chance);
        this.actionType = actionType;
    }

    @Override
    public boolean isSimilar(@NotNull PetSkinAbility ability) {
        if (!(ability instanceof DoubleLootAbility other)) return false;

        return this.actionType == other.actionType;
    }
}
