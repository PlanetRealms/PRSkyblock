package com.planetrealms.skyblock.booster.listener;

import com.planetrealms.commons.utils.ColorUtils;
import com.planetrealms.commons.utils.EnumUtils;
import com.planetrealms.commons.utils.NumberUtils;
import com.planetrealms.protocol.annotation.PRListener;
import com.planetrealms.protocol.logging.DebugSourceImpl;
import com.planetrealms.skyblock.booster.BoosterManager;
import com.planetrealms.skyblock.booster.item.BoosterItem;
import com.planetrealms.skyblock.booster.item.BoosterItemPDC;
import com.planetrealms.skyblock.config.PRMessages;
import com.planetrealms.skyblock.player.PRPlayer;
import com.planetrealms.skyblock.player.PRPlayerManager;
import com.planetrealms.skyblock.player.lost_items.PlayerItemDelivery;
import com.planetrealms.toolkit.task.Tasks;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.List;
import java.util.concurrent.CompletableFuture;

import static com.planetrealms.skyblock.PRSkyblock.DEBUG_LOGGER;
import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@PRListener
public class BoosterItemListener implements Listener {
    private final BoosterManager boosterManager = INSTANCE.getBoosterManager();
    private final PRPlayerManager playerManager = INSTANCE.getPlayerManager();

    @EventHandler(priority = EventPriority.HIGH)
    private void onBoosterItemInteract(PlayerInteractEvent event) {
        if (event.getHand() == EquipmentSlot.OFF_HAND || !event.getAction().isRightClick())
            return;

        final Player player = event.getPlayer();
        final ItemStack itemStack = player.getInventory().getItemInMainHand();
        if (!itemStack.hasItemMeta())
            return;

        final ItemMeta meta = itemStack.getItemMeta();
        if (!BoosterItemPDC.INSTANCE.has(meta))
            return;

        final BoosterItem boosterItem = (BoosterItem) BoosterItemPDC.INSTANCE.get(meta);
        if (boosterItem == null)
            return;

        event.setCancelled(true);

        // Reserve the item before the remote RPC to prevent rapid-click duplicate redemption.
        final ItemStack reserved = itemStack.clone();
        reserved.setAmount(1);
        itemStack.setAmount(itemStack.getAmount() - 1);

        final CompletableFuture<Boolean> future = switch (boosterItem.getTarget()) {
            case PLAYER -> this.boosterManager.addBooster(player.getUniqueId(), boosterItem);
            case PLANET -> this.boosterManager.addPlanetBooster(player.getUniqueId(), boosterItem);
            case GLOBAL -> this.boosterManager.addGlobalBooster(boosterItem);
        };

        future.whenComplete((success, error) ->
                INSTANCE.getTaskScheduler().schedule(Tasks.sync(INSTANCE, _ -> {
                    if (error == null && Boolean.TRUE.equals(success)) {
                        player.sendMessage(ColorUtils.color(
                                PRMessages.REDEEMED_PHYSICAL_BOOSTER.get(),
                                Placeholder.parsed("type", EnumUtils.getFancyName(boosterItem.getType())),
                                Placeholder.parsed("multiplier", NumberUtils.roundBy(boosterItem.getMultiplier(), 2) + "")
                        ));
                        return;
                    }

                    final PRPlayer prPlayer = this.playerManager.getFromCache(player.getUniqueId());
                    if (prPlayer != null) {
                        PlayerItemDelivery.deliver(prPlayer, List.of(reserved));
                    } else if (player.isOnline()) {
                        // Player data is unavailable; still try to return the reserved item.
                        if (!player.getInventory().addItem(reserved).isEmpty())
                            DEBUG_LOGGER.error(
                                    DebugSourceImpl.BOOSTER,
                                    player,
                                    "Unable to store returned physical booster without player data"
                            );
                    } else {
                        DEBUG_LOGGER.error(
                                DebugSourceImpl.PLAYER_DATA,
                                player,
                                "Player data unavailable while returning physical booster"
                        );
                    }

                    DEBUG_LOGGER.error(
                            DebugSourceImpl.BOOSTER,
                            player,
                            "Failed to redeem physical booster for " + player.getUniqueId(),
                            error
                    );
                }))
        );
    }
}
