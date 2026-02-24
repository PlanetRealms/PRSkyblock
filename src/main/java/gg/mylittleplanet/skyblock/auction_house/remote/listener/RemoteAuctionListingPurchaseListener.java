package gg.mylittleplanet.skyblock.auction_house.remote.listener;

import gg.mylittleplanet.commons.utils.ColorUtils;
import gg.mylittleplanet.protocol.annotation.MLPRemoteListener;
import gg.mylittleplanet.protocol.sound.MLPSound;
import gg.mylittleplanet.skyblock.auction_house.history.AuctionHistoryItem;
import gg.mylittleplanet.skyblock.auction_house.remote.event.RemoteAuctionListingPurchaseEvent;
import gg.mylittleplanet.skyblock.config.MLPMessages;
import gg.mylittleplanet.skyblock.player.deferred_messages.DeferredMessage;
import gg.mylittleplanet.skyblock.player.deferred_messages.PlayerDeferredMessagesManager;
import gg.mylittleplanet.skyblock.server.remote.SkyblockRemoteEventSubscriber;
import gg.mylittleplanet.toolkit.task.TaskScheduler;
import gg.mylittleplanet.toolkit.task.Tasks;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;

import org.bson.types.ObjectId;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

import java.util.Map;

@MLPRemoteListener(RemoteAuctionListingPurchaseEvent.class)
public class RemoteAuctionListingPurchaseListener
        implements SkyblockRemoteEventSubscriber<RemoteAuctionListingPurchaseEvent> {
    private final TaskScheduler taskScheduler = INSTANCE.getTaskScheduler();
    private final PlayerDeferredMessagesManager deferredMessageManager = INSTANCE.getPlayerDeferredMessagesManager();

    @Override
    public void onEventInternal(@NotNull RemoteAuctionListingPurchaseEvent event) {
        final AuctionHistoryItem item = event.getItem();
        INSTANCE.getAuctionHouseManager().removeFromCache(item.getAuctionId());
        INSTANCE.getAuctionHistoryManager().addToCache(item);

        this.taskScheduler.schedule(Tasks.sync(INSTANCE, ctx -> {
            final Player seller = Bukkit.getPlayer(item.getSellerId());

            final Component message = ColorUtils.color(MLPMessages.AUCTION_ITEM_SOLD.get(),
                    Placeholder.parsed("player", item.getBuyerName()),
                    Placeholder.parsed("price", event.getItem().getFormattedPrice()));
            final String soundId = "auction-item-sold";
            if (seller != null) {
                seller.sendMessage(message);
                INSTANCE.getSounds().get(soundId).play(seller);
                return;
            }

            final DeferredMessage deferredMessage = new DeferredMessage(
                    new ObjectId(),
                    item.getSellerId(),
                    MiniMessage.miniMessage().serialize(message),
                    soundId,
                    null,
                    "auction-item-sold",
                    Map.of(
                            "player_id", item.getSellerId().toString(),
                            "auction_id", item.getAuctionId().toString()
                    )
            );
            this.deferredMessageManager.addValue(item.getSellerId(), deferredMessage, true);
        }));
    }
}
