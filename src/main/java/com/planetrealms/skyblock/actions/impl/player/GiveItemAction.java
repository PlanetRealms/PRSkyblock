package com.planetrealms.skyblock.actions.impl.player;

import com.planetrealms.skyblock.actions.CustomAction;
import com.planetrealms.skyblock.actions.context.PlayerActionContext;
import com.planetrealms.skyblock.player.lost_items.PlayerItemDelivery;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNullByDefault;

import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

@NotNullByDefault
public class GiveItemAction extends CustomAction<PlayerActionContext> {
    public GiveItemAction() {
        super(PlayerActionContext.class, false);
    }

    @Override
    public CompletableFuture<Boolean> runAction(
            PlayerActionContext context,
            String[] args,
            Map<String, String> runtimePlaceholders
    ) {
        final Material material = Material.valueOf(args[0].toUpperCase(Locale.ROOT));
        final int amount = Integer.parseInt(args[1]);
        PlayerItemDelivery.deliver(
                context.getPlayer(),
                List.of(new ItemStack(material, amount))
        );
        return CompletableFuture.completedFuture(true);
    }
}
