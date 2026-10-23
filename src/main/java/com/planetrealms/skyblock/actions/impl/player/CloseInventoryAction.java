package com.planetrealms.skyblock.actions.impl.player;

import com.planetrealms.skyblock.actions.CustomAction;
import com.planetrealms.skyblock.actions.context.PlayerActionContext;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.jetbrains.annotations.NotNullByDefault;

import java.util.Map;
import java.util.concurrent.CompletableFuture;

@NotNullByDefault
public class CloseInventoryAction extends CustomAction<PlayerActionContext> {

    public CloseInventoryAction() {
        super(PlayerActionContext.class, false);
    }

    @Override
    public CompletableFuture<Boolean> runAction(PlayerActionContext contextType,
                                                String[] args,
                                                Map<String, String> runtimePlaceholders) {
        final Player player = contextType.getPlayer().getOnlinePlayer();
        if (player == null)
            return CompletableFuture.completedFuture(false);

        player.closeInventory(InventoryCloseEvent.Reason.PLUGIN);
        return CompletableFuture.completedFuture(true);
    }
}
