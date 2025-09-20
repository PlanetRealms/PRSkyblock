package gg.mylittleplanet.skyblock.actions.impl.defaults;

import gg.mylittleplanet.commons.utils.ColorUtils;
import gg.mylittleplanet.skyblock.actions.CustomAction;
import gg.mylittleplanet.skyblock.actions.context.ActionContext;
import org.bukkit.Bukkit;
import org.jetbrains.annotations.NotNull;

import java.util.Arrays;
import java.util.Map;

public class BroadcastAction extends CustomAction<ActionContext> {

    @Override
    public boolean runAction(@NotNull ActionContext contextType,
                             @NotNull String @NotNull [] args,
                             @NotNull Map<@NotNull String, @NotNull String> runtimePlaceholders) {
        final String message = String.join("<newline>", Arrays.copyOfRange(args, 1, args.length));
        Bukkit.broadcast(ColorUtils.color(message));
        return true;
    }

    @Override
    public @NotNull Class<ActionContext> getContextClass() {
        return ActionContext.class;
    }
}
