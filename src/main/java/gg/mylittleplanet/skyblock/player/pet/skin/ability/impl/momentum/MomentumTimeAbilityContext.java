package gg.mylittleplanet.skyblock.player.pet.skin.ability.impl.momentum;

import gg.mylittleplanet.skyblock.player.pet.PlayerPetInstance;
import gg.mylittleplanet.skyblock.player.pet.skin.ability.PetSkinAbilityContext;
import lombok.Getter;
import lombok.Setter;
import org.jetbrains.annotations.NotNull;

@Setter
@Getter
public class MomentumTimeAbilityContext extends PetSkinAbilityContext<MomentumTimeAbility> {
    private long momentumTime;
    public MomentumTimeAbilityContext(@NotNull PlayerPetInstance petInstance, long momentumTime) {
        super(MomentumTimeAbility.class, petInstance);
        this.momentumTime = momentumTime;
    }
}
