package gg.mylittleplanet.skyblock.auction_house;

import com.google.common.cache.CacheBuilder;
import com.mongodb.client.result.DeleteResult;
import gg.mylittleplanet.commons.mongo.MongoDataMapManager;
import gg.mylittleplanet.morphia.Datastore;
import gg.mylittleplanet.morphia.query.filters.Filters;
import gg.mylittleplanet.skyblock.auction_house.remote.event.RemoteAuctionListingAddEvent;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.toolkit.task.TaskScheduler;
import gg.mylittleplanet.toolkit.task.Tasks;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;
import java.util.function.Consumer;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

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

    /**
     * Adds an item to the cache, without saving it to database.
     * Used for remote listeners.
     * @param item Item to add
     */
    public void addToCache(@NotNull AuctionHouseItem item) {
        this.add(item.getAuctionId(), item);
        this.getModifiedKeys().remove(item.getAuctionId());
    }

    /**
     * Create an auction house item.
     * @param item Item to save
     * @implNote This is safe to call from main thread, since the actual saving is done asynchronously.
     */
    public void addItemAsync(@NotNull AuctionHouseItem item) {
        this.addToCache(item);

        INSTANCE.getRemoteEventBus().post(new RemoteAuctionListingAddEvent(item));
        this.taskScheduler.schedule(Tasks.async(INSTANCE, ctx -> this.saveValue(item)));
    }


    /**
     * Remove an auction house item.
     * @param item Item to save
     * @param callback Callback consumer - returns whether it was successful or not.
     * @implNote This is safe to call from main thread, since the actual saving is done asynchronously.
     */
    public void removeItemAsync(@NotNull AuctionHouseItem item, @NotNull Consumer<Boolean> callback) {
        super.removeFromCache(item.getAuctionId());
        final Object id = this.getKeyToId().apply(item.getAuctionId());
        this.taskScheduler.schedule(Tasks.async(INSTANCE, ctx -> {
            final DeleteResult result = this.getDatastore().find(this.getEntityClass())
                    .filter(Filters.eq("_id", id))
                    .delete();
            callback.accept(result.getDeletedCount() == 1);
        }));
    }

    /**
     * Get the number of auctions this player has active.
     * @param player Player to check
     * @return Amount of running auctions
     */
    public int getCurrentAuctions(@NotNull MLPPlayer player) {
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