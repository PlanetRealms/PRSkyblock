package gg.mylittleplanet.skyblock.player.pet.skin.ability.impl.double_loot;

import gg.mylittleplanet.skyblock.loot.custom.event.CustomLootActionFireEvent;
import gg.mylittleplanet.skyblock.player.pet.PlayerPetInstance;
import gg.mylittleplanet.skyblock.player.pet.skin.ability.PetSkinAbilityContext;
import lombok.Getter;
import lombok.Setter;
import org.jetbrains.annotations.NotNull;

@Setter
@Getter
public class DoubleLootAbilityContext extends PetSkinAbilityContext<DoubleLootAbility> {

    private final @NotNull CustomLootActionFireEvent event;
    public DoubleLootAbilityContext(@NotNull PlayerPetInstance petInstance, @NotNull CustomLootActionFireEvent event) {
        super(DoubleLootAbility.class, petInstance);
        this.event = event;
    }
}
