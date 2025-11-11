package gg.mylittleplanet.skyblock.ability.impl.custom_action;

import gg.mylittleplanet.skyblock.ability.BaseAbilityContext;
import gg.mylittleplanet.skyblock.actions.context.ActionContext;
import lombok.Getter;
import lombok.Setter;
import org.jetbrains.annotations.NotNull;

import java.util.List;

@Setter
@Getter
public class CustomActionAbilityContext extends BaseAbilityContext<CustomActionAbility> {
    private final @NotNull List<@NotNull String> actions;
    private final @NotNull ActionContext actionContext;

    public CustomActionAbilityContext(@NotNull List<@NotNull String> actions,
                                      @NotNull ActionContext actionContext) {
        super(CustomActionAbility.class);
        this.actions = actions;
        this.actionContext = actionContext;
    }
}
