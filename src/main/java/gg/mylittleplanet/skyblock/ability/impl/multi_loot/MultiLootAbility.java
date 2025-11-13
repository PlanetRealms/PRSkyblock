package gg.mylittleplanet.skyblock.ability.impl.multi_loot;

import gg.mylittleplanet.skyblock.ability.Ability;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;

@Getter
public class MultiLootAbility extends Ability {
    private final @NotNull LootType lootType;
    private final int amount;

    public MultiLootAbility(float chance, @NotNull LootType lootType, int amount) {
        super(chance);
        this.lootType = lootType;
        this.amount = amount;
    }

    @Override
    public boolean isSameAs(@NotNull Ability other) {
        if (!(other instanceof MultiLootAbility otherMultiLoot)) return false;
        return this.amount == otherMultiLoot.amount;
    }

    public enum LootType {
        BLOCK_BREAK,
        CROP_BREAK,
        ENTITY_KILL,
        FISH_CATCH
    }
}
