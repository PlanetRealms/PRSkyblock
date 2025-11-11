package gg.mylittleplanet.skyblock.ability.impl.multi_loot;

import gg.mylittleplanet.skyblock.ability.AbilityContext;
import lombok.Getter;
import lombok.Setter;
import org.jetbrains.annotations.NotNull;

@Setter
@Getter
public class MultiLootAbilityContext extends AbilityContext<MultiLootAbility> {
    private final @NotNull MultiLootAbility.LootType lootType;
    private final int originalLootLoops;
    private int newLootLoops;

    public MultiLootAbilityContext(@NotNull MultiLootAbility.LootType lootType,
                                   int originalLootLoops) {
        super(MultiLootAbility.class);
        this.lootType = lootType;
        this.originalLootLoops = originalLootLoops;
        this.newLootLoops = originalLootLoops;
    }
}
