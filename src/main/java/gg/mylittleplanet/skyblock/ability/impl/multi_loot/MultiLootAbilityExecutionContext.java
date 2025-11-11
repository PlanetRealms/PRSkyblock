package gg.mylittleplanet.skyblock.ability.impl.multi_loot;

import gg.mylittleplanet.skyblock.ability.execution.AbilityExecutionContext;
import lombok.Getter;
import lombok.Setter;
import org.jetbrains.annotations.NotNull;

@Setter
@Getter
public class MultiLootAbilityExecutionContext extends AbilityExecutionContext<MultiLootAbility> {
    private final @NotNull MultiLootAbility.LootType lootType;
    private final int originalLootLoops;
    private int newLootLoops;

    public MultiLootAbilityExecutionContext(@NotNull MultiLootAbility.LootType lootType,
                                            int originalLootLoops) {
        super(MultiLootAbility.class);
        this.lootType = lootType;
        this.originalLootLoops = originalLootLoops;
        this.newLootLoops = originalLootLoops;
    }
}
