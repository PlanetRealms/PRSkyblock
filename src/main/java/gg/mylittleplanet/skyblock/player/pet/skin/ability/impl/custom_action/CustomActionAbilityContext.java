package gg.mylittleplanet.skyblock.player.pet.skin.ability.impl.custom_action;

import gg.mylittleplanet.skyblock.actions.context.ActionContext;
import gg.mylittleplanet.skyblock.player.pet.PlayerPetInstance;
import gg.mylittleplanet.skyblock.player.pet.skin.ability.PetSkinAbilityContext;
import lombok.Getter;
import lombok.Setter;
import org.jetbrains.annotations.NotNull;

import java.util.List;

@Setter
@Getter
public class CustomActionAbilityContext extends PetSkinAbilityContext<CustomActionAbility> {
    private final @NotNull List<@NotNull String> actions;
    private final @NotNull ActionContext actionContext;

    public CustomActionAbilityContext(@NotNull PlayerPetInstance petInstance,
                                      @NotNull List<@NotNull String> actions,
                                      @NotNull ActionContext actionContext) {
        super(CustomActionAbility.class, petInstance);
        this.actions = actions;
        this.actionContext = actionContext;
    }
}
