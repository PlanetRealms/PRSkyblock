package gg.mylittleplanet.skyblock.player.pet.ability;

import gg.mylittleplanet.skyblock.ability.Ability;
import gg.mylittleplanet.skyblock.ability.AbilityContext;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.pet.PlayerPetInstance;
import gg.mylittleplanet.skyblock.player.pet.skin.ability.PetSkinAbilityExecutor;
import lombok.experimental.UtilityClass;

import java.util.List;
import java.util.Map;

@UtilityClass
public class PetAbilityApplier {

    public static <
            T extends Ability,
            C extends AbilityContext<T>
            >
    void handleApply(PetSkinAbilityExecutor<T, C> executor, C context, PlayerPetInstance petInstance) {
        final MLPPlayer player = petInstance.getPlayer();

        executor.getAppliedAbilities(player.getPlayerId())
                .forEach(executor::unHandleAll);
        executor.handle(new PetAbilityExecution<>(context, petInstance));
    }

    public static <
            T extends Ability,
            C extends AbilityContext<T>
            >
    void handleUnApply(PetSkinAbilityExecutor<T, C> executor, PlayerPetInstance petInstance) {
        final MLPPlayer player = petInstance.getPlayer();
        final Map<PetAbilityExecution<T, C>, List<T>> entries = Map.copyOf(executor.getAppliedAbilities(player.getPlayerId()));
        entries.forEach(executor::unHandleAll);
    }
}
