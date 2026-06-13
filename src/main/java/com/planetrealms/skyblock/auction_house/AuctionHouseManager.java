package com.planetrealms.skyblock.auction_house;

import com.google.common.cache.CacheBuilder;
import com.mongodb.client.result.DeleteResult;
import com.planetrealms.commons.mongo.MongoDataMapManager;
import com.planetrealms.morphia.Datastore;
import com.planetrealms.morphia.query.filters.Filters;
import com.planetrealms.skyblock.auction_house.remote.event.RemoteAuctionListingAddEvent;
import com.planetrealms.skyblock.player.PRPlayer;
import com.planetrealms.toolkit.task.TaskScheduler;
import com.planetrealms.toolkit.task.Tasks;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;
import java.util.function.Consumer;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

/**
 * MongoDB-backed manager for AuctionHouseItem entities using Morphia.
 */
public class AuctionHouseManager extends MongoDataMapManager<UUID, AuctionHouseItem> {
    private final TaskScheduler taskScheduler = INSTANCE.getTaskScheduler();

    public AuctionHouseManager(@NotNull Datastore datastore) {
        super(
                CacheBuilder.newBuilder().build(),
                datastore,
                AuctionHouseItem.class,
                uuid -> uuid
        );
    }

    @Override
    public void scheduleSaving(@NotNull Runnable saveAction) {

    }

    @Override
    public boolean saveAction() {
        throw new UnsupportedOperationException("Auctions cannot be saved with this method.");
    }

    public boolean addToCache(@NotNull AuctionHouseItem item) {
        return super.addToCache(item.getAuctionId(), item);
    }

    public void addItemAsync(@NotNull AuctionHouseItem item) {
        this.addToCache(item);

        INSTANCE.getRemoteEventBus().post(new RemoteAuctionListingAddEvent(item));
        this.taskScheduler.schedule(Tasks.async(INSTANCE, ctx -> this.saveValue(item)));
    }

    /**
     * Remove an item from the database asynchronously.
     * @param item Item to delete
     * @param callback Callback response. Returns true if the item was deleted by this server. Consumer runs synchronously.
     */
    public void removeItemAsync(@NotNull AuctionHouseItem item, @NotNull Consumer<@NotNull Boolean> callback) {
        super.removeFromCache(item.getAuctionId());
        final Object id = this.getKeyToId().apply(item.getAuctionId());
        this.taskScheduler.schedule(Tasks.async(INSTANCE, ctx -> {
            final DeleteResult result = this.getDatastore().find(this.getEntityClass())
                    .filter(Filters.eq("_id", id))
                    .delete();
            this.taskScheduler.schedule(Tasks.sync(INSTANCE, ctx2 -> callback.accept(result.getDeletedCount() == 1)));
        }));
    }

    public int getCurrentAuctions(@NotNull PRPlayer player) {
        return Math.toIntExact(player.getExpiredAuctionItems().size() + this.getValues().stream()
                .filter(auction -> auction.getSellerId().equals(player.getPlayerId()))
                .count()
        );
    }

    @Override
    protected @NotNull UUID extractKeyFromValue(@NotNull AuctionHouseItem value) {
        return value.getAuctionId();
    }
}