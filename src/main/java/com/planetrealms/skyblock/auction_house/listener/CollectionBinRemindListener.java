package com.planetrealms.skyblock.auction_house.listener;

import com.planetrealms.commons.utils.ColorUtils;
import com.planetrealms.protocol.annotation.PRListener;
import com.planetrealms.skyblock.auction_house.AuctionHouseItem;
import com.planetrealms.skyblock.config.PRMessages;
import com.planetrealms.skyblock.player.PRPlayer;
import com.planetrealms.skyblock.player.event.PlayerNetworkJoinEvent;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;

import java.util.Set;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@PRListener
public class CollectionBinRemindListener implements Listener {

    @EventHandler(ignoreCancelled = true)
    public void onCollectionBin(PlayerNetworkJoinEvent event) {
        final PRPlayer prPlayer = event.getPlayer();
        final Set<AuctionHouseItem> items = prPlayer.getExpiredAuctionItems();

        final int count = items.size() + INSTANCE.getAuctionHouseManager()
                .getExpiredItems(prPlayer.getPlayerId()).size();

        if (count > 0)
            prPlayer.getOnlinePlayer().sendMessage(ColorUtils.color(
                    PRMessages.COLLECTION_BIN_REMINDER.get(),
                    Placeholder.parsed("items", String.valueOf(count))
            ));
    }
}
