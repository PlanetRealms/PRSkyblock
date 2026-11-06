package com.planetrealms.skyblock.auction_house.gui;

import com.planetrealms.commons.utils.ColorUtils;
import com.planetrealms.skyblock.config.PRMessages;
import com.planetrealms.toolkit.task.Tasks;
import lombok.experimental.UtilityClass;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryCloseEvent;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@UtilityClass
public class AuctionActionUnavailableHandler {

    public static void handle(Player player) {
        INSTANCE.getTaskScheduler().schedule(Tasks.sync(INSTANCE, _ -> {
            if (!player.isOnline())
                return;

            player.closeInventory(InventoryCloseEvent.Reason.PLUGIN);
            player.sendMessage(ColorUtils.color(PRMessages.AUCTION_LISTING_UNAVAILABLE.get()));
            INSTANCE.getSounds().get("auction-listing-unavailable").play(player);
        }));
    }
}
