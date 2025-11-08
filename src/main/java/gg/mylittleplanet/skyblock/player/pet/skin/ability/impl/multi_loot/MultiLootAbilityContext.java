package gg.mylittleplanet.skyblock.player.pet.skin.ability.impl.multi_loot;

import gg.mylittleplanet.skyblock.player.pet.PlayerPetInstance;
import gg.mylittleplanet.skyblock.player.pet.skin.ability.PetSkinAbilityContext;
import lombok.Getter;
import lombok.Setter;
import org.jetbrains.annotations.NotNull;

@Setter
@Getter
public class MultiLootAbilityContext extends PetSkinAbilityContext<MultiLootAbility> {
    private final @NotNull MultiLootAbility.LootType lootType;
    private final int originalLootLoops;
    private int newLootLoops;

    public MultiLootAbilityContext(@NotNull PlayerPetInstance petInstance,
                                   @NotNull MultiLootAbility.LootType lootType,
                                   int originalLootLoops) {
        super(MultiLootAbility.class, petInstance);
        this.lootType = lootType;
        this.originalLootLoops = originalLootLoops;
        this.newLootLoops = originalLootLoops;
    }
}
