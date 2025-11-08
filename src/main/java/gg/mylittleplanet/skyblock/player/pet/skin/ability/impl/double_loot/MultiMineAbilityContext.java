package gg.mylittleplanet.skyblock.player.pet.skin.ability.impl.double_loot;

import gg.mylittleplanet.skyblock.player.pet.PlayerPetInstance;
import gg.mylittleplanet.skyblock.player.pet.skin.ability.PetSkinAbilityContext;
import lombok.Getter;
import lombok.Setter;
import org.bukkit.event.block.BlockBreakEvent;
import org.jetbrains.annotations.NotNull;

@Setter
@Getter
public class MultiMineAbilityContext extends PetSkinAbilityContext<MultiMineAbility> {
    private final @NotNull BlockBreakEvent event;
    private int blocksBroken;

    public MultiMineAbilityContext(@NotNull PlayerPetInstance petInstance, @NotNull BlockBreakEvent event) {
        super(MultiMineAbility.class, petInstance);
        this.event = event;
    }
}
