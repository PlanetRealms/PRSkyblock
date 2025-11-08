package gg.mylittleplanet.skyblock.player.pet.skin.ability.impl.multi_loot;

import gg.mylittleplanet.skyblock.player.pet.skin.ability.PetSkinAbility;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;

@Getter
public class MultiLootAbility extends PetSkinAbility {
    private final @NotNull LootType lootType;
    private final int amount;

    public MultiLootAbility(float chance, @NotNull LootType lootType, int amount) {
        super(chance);
        this.lootType = lootType;
        this.amount = amount;
    }

    @Override
    public boolean isSimilar(@NotNull PetSkinAbility other) {
        if (!(other instanceof MultiLootAbility otherMultiLoot)) return false;
        return this.amount == otherMultiLoot.amount;
    }

    public enum LootType {
        BLOCK,
        CROP,
        ENTITY,
    }
}
