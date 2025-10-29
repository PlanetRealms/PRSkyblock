package gg.mylittleplanet.skyblock.player.pet.skin.ability.impl.double_loot;

import gg.mylittleplanet.skyblock.player.pet.PlayerPetInstance;
import gg.mylittleplanet.skyblock.player.pet.skin.ability.PetSkinAbilityContext;
import lombok.Getter;
import lombok.Setter;
import org.bukkit.event.block.BlockBreakEvent;
import org.jetbrains.annotations.NotNull;

@Setter
@Getter
public class DoubleOreAbilityContext extends PetSkinAbilityContext<DoubleOreAbility> {
    private final @NotNull BlockBreakEvent event;
    private int blocksBroken;

    public DoubleOreAbilityContext(@NotNull PlayerPetInstance petInstance, @NotNull BlockBreakEvent event) {
        super(DoubleOreAbility.class, petInstance);
        this.event = event;
    }
}
