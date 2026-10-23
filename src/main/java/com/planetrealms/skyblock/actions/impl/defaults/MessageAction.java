package com.planetrealms.skyblock.actions.impl.defaults;

import com.planetrealms.commons.utils.ColorUtils;
import com.planetrealms.skyblock.actions.CustomAction;
import com.planetrealms.skyblock.actions.context.ActionContext;
import me.clip.placeholderapi.PlaceholderAPI;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNullByDefault;

import java.util.Arrays;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

@NotNullByDefault
public class MessageAction extends CustomAction<ActionContext> {
    
    public MessageAction() {
        super(ActionContext.class, true);
    }

    @Override
    public CompletableFuture<Boolean> runAction(ActionContext contextType,
                                                String[] args,
                                                Map<String, String> runtimePlaceholders) {
        final String targetName = args[0];
        String message = String.join(":", Arrays.copyOfRange(args, 1, args.length));

        final Player target = Bukkit.getPlayer(targetName);
        if (target == null || !target.isOnline()) return CompletableFuture.completedFuture(false);

        message = PlaceholderAPI.setPlaceholders(target, message);

        target.sendMessage(ColorUtils.color(message));
        return CompletableFuture.completedFuture(true);
    }
}
