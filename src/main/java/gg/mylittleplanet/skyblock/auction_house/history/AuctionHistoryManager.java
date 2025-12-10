package gg.mylittleplanet.skyblock.auction_house.history;

import com.google.common.cache.CacheBuilder;
import gg.mylittleplanet.commons.mongo.MongoDataMapManager;
import gg.mylittleplanet.morphia.Datastore;
import gg.mylittleplanet.morphia.query.filters.Filters;
import gg.mylittleplanet.skyblock.auction_house.AuctionHouseItem;
import gg.mylittleplanet.skyblock.auction_house.remote.event.RemoteAuctionListingPurchaseEvent;
import gg.mylittleplanet.skyblock.auction_house.task.AuctionHistoryItemExpiryTask;
import gg.mylittleplanet.toolkit.task.TaskScheduler;
import gg.mylittleplanet.toolkit.task.Tasks;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

/**
 * MongoDB-backed manager for AuctionHistoryItem entities using Morphia.
 */
public class AuctionHistoryManager extends MongoDataMapManager<UUID, AuctionHistoryItem> {
    private final TaskScheduler taskScheduler = INSTANCE.getTaskScheduler();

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

    /**
     * Adds an item to the cache, without saving it to database.
     * Used for remote listeners.
     * @param item Item to add
     */
    public void addToCache(@NotNull AuctionHistoryItem item) {
        this.add(item.getAuctionId(), item);
        this.getModifiedKeys().remove(item.getAuctionId());
    }

    /**
     * Create a history item.
     * @param item Item to save
     * @param buyerId Buyer of the item
     * @implNote This is safe to call from main thread, since the actual saving is done asynchronously.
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
    }

    /**
     * Remove an item from the cache.
     * @param item Item to remove
     * @implNote This is safe to call from main thread, since the actual removal is done asynchronously.
     */
    public void removeItemAsync(@NotNull AuctionHistoryItem item) {
        super.removeFromCache(item.getAuctionId());
        final Object id = this.getKeyToId().apply(item.getAuctionId());
        this.taskScheduler.schedule(Tasks.async(INSTANCE, ctx ->
                this.getDatastore().find(this.getEntityClass())
                        .filter(Filters.eq("_id", id))
                        .delete()));
    }


    @Override
    protected @NotNull UUID extractKeyFromValue(@NotNull AuctionHistoryItem value) {
        return value.getAuctionId();
    }
}