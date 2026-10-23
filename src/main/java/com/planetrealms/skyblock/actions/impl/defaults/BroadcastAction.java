package com.planetrealms.skyblock.actions.impl.defaults;

import com.planetrealms.commons.utils.ColorUtils;
import com.planetrealms.skyblock.actions.CustomAction;
import com.planetrealms.skyblock.actions.context.ActionContext;
import org.bukkit.Bukkit;
import org.jetbrains.annotations.NotNullByDefault;

import java.util.Arrays;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

@NotNullByDefault
public class BroadcastAction extends CustomAction<ActionContext> {

    public BroadcastAction() {
        super(ActionContext.class, true);
    }

    @Override
    public CompletableFuture<Boolean> runAction(ActionContext contextType,
                                                String[] args,
                                                Map<String, String> runtimePlaceholders) {
        final String message = String.join("<newline>", Arrays.copyOfRange(args, 1, args.length));
        Bukkit.broadcast(ColorUtils.color(message));
        return CompletableFuture.completedFuture(true);
    }
}
