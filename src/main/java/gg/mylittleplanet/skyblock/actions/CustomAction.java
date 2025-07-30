package gg.mylittleplanet.skyblock.actions;

import gg.mylittleplanet.skyblock.actions.context.ActionContext;
import org.jetbrains.annotations.NotNull;

import java.util.Map;

public abstract class CustomAction<T extends ActionContext> {

    public abstract boolean runAction(@NotNull T context,
                                      @NotNull String @NotNull [] args,
                                      @NotNull Map<@NotNull String, @NotNull String> runtimePlaceholders);

    public abstract @NotNull Class<T> getContextClass();
}
