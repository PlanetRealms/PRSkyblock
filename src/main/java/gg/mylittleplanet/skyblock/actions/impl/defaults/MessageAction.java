package gg.mylittleplanet.skyblock.actions.impl.defaults;

import gg.mylittleplanet.commons.utils.ColorUtils;
import gg.mylittleplanet.skyblock.actions.CustomAction;
import gg.mylittleplanet.skyblock.actions.context.ActionContext;
import me.clip.placeholderapi.PlaceholderAPI;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.Arrays;
import java.util.Map;

public class MessageAction extends CustomAction<ActionContext> {
    @Override
    public boolean runAction(@NotNull ActionContext contextType,
                             @NotNull String @NotNull [] args,
                             @NotNull Map<@NotNull String, @NotNull String> runtimePlaceholders) {
        final String targetName = args[0];
        String message = String.join("<newline>", Arrays.copyOfRange(args, 1, args.length));

        final Player target = Bukkit.getPlayer(targetName);
        if (target == null || !target.isOnline()) return false;

        message = PlaceholderAPI.setPlaceholders(target, message);

        target.sendMessage(ColorUtils.color(message));
        return true;
    }

    @Override
    public @NotNull Class<ActionContext> getContextClass() {
        return ActionContext.class;
    }
}
