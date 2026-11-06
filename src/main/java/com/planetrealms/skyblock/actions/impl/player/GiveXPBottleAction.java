package com.planetrealms.skyblock.actions.impl.player;

import com.planetrealms.skyblock.actions.CustomAction;
import com.planetrealms.skyblock.actions.context.PlayerActionContext;
import com.planetrealms.skyblock.player.config.PlayerConfig;
import com.planetrealms.skyblock.player.lost_items.PlayerItemDelivery;
import com.planetrealms.skyblock.player.xp.pdc.XPBottlePDC;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNullByDefault;

import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

@NotNullByDefault
public class GiveXPBottleAction extends CustomAction<PlayerActionContext> {
    public GiveXPBottleAction() {
        super(PlayerActionContext.class, false);
    }

    @Override
    public CompletableFuture<Boolean> runAction(
            PlayerActionContext context,
            String[] args,
            Map<String, String> runtimePlaceholders
    ) {
        final int xp = Integer.parseInt(args[0]);
        final int amount = args.length > 1 ? Integer.parseInt(args[1]) : 1;
        final ItemStack bottle = PlayerConfig.XP_BOTTLE_ITEM.get()
                .clone()
                .setTagResolvers(Placeholder.parsed("xp", String.valueOf(xp)))
                .builder()
                .pdcKey(XPBottlePDC.INSTANCE, xp)
                .amount(amount)
                .build();
        PlayerItemDelivery.deliver(context.getPlayer(), List.of(bottle));
        return CompletableFuture.completedFuture(true);
    }
}
