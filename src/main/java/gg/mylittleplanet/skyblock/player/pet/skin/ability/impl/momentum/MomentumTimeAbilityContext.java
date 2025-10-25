package gg.mylittleplanet.skyblock.player.pet.skin.ability.impl.momentum;

import gg.mylittleplanet.skyblock.player.momentum.booster.TemporaryMomentumBooster;
import gg.mylittleplanet.skyblock.player.pet.PlayerPetInstance;
import gg.mylittleplanet.skyblock.player.pet.skin.ability.AppliedValueTracker;
import gg.mylittleplanet.skyblock.player.pet.skin.ability.PetSkinAbilityContext;
import lombok.Getter;
import lombok.Setter;
import org.jetbrains.annotations.NotNull;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Setter
@Getter
public class MomentumTimeAbilityContext extends PetSkinAbilityContext<MomentumTimeAbility> implements AppliedValueTracker<MomentumTimeAbility, TemporaryMomentumBooster> {
    private final @NotNull Map<@NotNull MomentumTimeAbility, @NotNull List<TemporaryMomentumBooster>> appliedValues = new HashMap<>();

    public MomentumTimeAbilityContext(@NotNull PlayerPetInstance petInstance) {
        super(MomentumTimeAbility.class, petInstance);
    }
}
