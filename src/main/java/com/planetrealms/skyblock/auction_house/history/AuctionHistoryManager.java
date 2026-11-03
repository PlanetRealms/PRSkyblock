package com.planetrealms.skyblock.auction_house.history;

import com.google.common.cache.CacheBuilder;
import com.planetrealms.commons.mongo.MongoDataMapManager;
import com.planetrealms.commons.utils.ColorUtils;
import com.planetrealms.morphia.Datastore;
import com.planetrealms.morphia.query.filters.Filters;
import com.planetrealms.skyblock.auction_house.AuctionHouseItem;
import com.planetrealms.skyblock.auction_house.remote.event.RemoteAuctionListingPurchaseEvent;
import com.planetrealms.skyblock.auction_house.task.AuctionHistoryItemExpiryTask;
import com.planetrealms.skyblock.config.PRMessages;
import com.planetrealms.skyblock.player.PRPlayerManager;
import com.planetrealms.skyblock.player.deferred_messages.DeferredMessage;
import com.planetrealms.skyblock.player.deferred_messages.PlayerDeferredMessagesManager;
import com.planetrealms.toolkit.task.TaskScheduler;
import com.planetrealms.toolkit.task.Tasks;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bson.types.ObjectId;
import org.jetbrains.annotations.NotNull;

import java.util.Map;
import java.util.Set;
import java.util.UUID;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

/**
 * MongoDB-backed manager for AuctionHistoryItem entities using Morphia.
 */
public class AuctionHistoryManager extends MongoDataMapManager<UUID, AuctionHistoryItem> {
    private final TaskScheduler taskScheduler = INSTANCE.getTaskScheduler();
    private final PRPlayerManager playerManager = INSTANCE.getPlayerManager();
    private final PlayerDeferredMessagesManager deferredMessagesManager = INSTANCE.getPlayerDeferredMessagesManager();

    public AuctionHistoryManager(@NotNull Datastore datastore) {
        super(CacheBuilder.newBuilder().build(),
                datastore,
                AuctionHistoryItem.class,
                uuid -> uuid
        );
        this.taskScheduler.schedule(new AuctionHistoryItemExpiryTask());
    }

    @Override
    public void scheduleSaving(@NotNull Runnable saveAction) {

    }

    @Override
    public boolean saveAction() {
        throw new UnsupportedOperationException("Auctions cannot be saved with this method.");
    }

    public void addToCache(@NotNull AuctionHistoryItem item) {
        this.addToCache(item.getAuctionId(), item);
    }

    /**
     * Create an item in the history section of the Auction House.
     * The saving is done asynchronously.
     * This also sends a message and sound to the seller if online,
     * or adds it as a deferred message.
     *
     * @param item    Item to save
     * @param buyerId Buyer of the item
     */
    public void createHistoryAsync(@NotNull AuctionHouseItem item, @NotNull UUID buyerId) {
        final AuctionHistoryItem historyItem = new AuctionHistoryItem(
                item.getAuctionId(),
                item.getSellerId(),
                buyerId,
                item.getPrice(),
                item.getItemStack(),
                System.currentTimeMillis()
        );

        this.addToCache(historyItem);

        INSTANCE.getRemoteEventBus().post(new RemoteAuctionListingPurchaseEvent(historyItem));
        this.taskScheduler.schedule(Tasks.async(INSTANCE, ctx -> this.saveValue(historyItem)));

        final UUID sellerId = item.getSellerId();
        final Component message = ColorUtils.color(PRMessages.AUCTION_ITEM_SOLD.get(),
                Placeholder.parsed("player", historyItem.getBuyerName()),
                Placeholder.parsed("price", item.getFormattedPrice())
        );
        final String soundId = "auction-item-sold";

        if (this.playerManager.isOnline(sellerId)) {
            final Set<UUID> targetSet = Set.of(sellerId);
            this.playerManager.sendMessageToProxyPlayers(
                    targetSet,
                    message
            );
            this.playerManager.sendSoundToProxyPlayers(
                    targetSet,
                    INSTANCE.getSounds().get(soundId)
            );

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
        this.deferredMessagesManager.addValue(item.getSellerId(), deferredMessage, true);
    }

    public void removeItemAsync(@NotNull AuctionHistoryItem item) {
        super.removeFromCache(item.getAuctionId());
        final Object id = this.getKeyToId().apply(item.getAuctionId());
        this.taskScheduler.schedule(Tasks.async(INSTANCE, ctx ->
                this.getDatastore().find(this.getEntityClass())
                        .filter(Filters.eq("_id", id))
                        .delete()
        ));
    }


    @Override
    protected @NotNull UUID extractKeyFromValue(@NotNull AuctionHistoryItem value) {
        return value.getAuctionId();
    }
}