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

    public void addToCache(@NotNull AuctionHouseItem item) {
        this.add(item.getAuctionId(), item);
        this.getModifiedKeys().remove(item.getAuctionId());
    }

    public void addItemAsync(@NotNull AuctionHouseItem item) {
        this.addToCache(item);

        INSTANCE.getRemoteEventBus().post(new RemoteAuctionListingAddEvent(item));
        this.taskScheduler.schedule(Tasks.async(INSTANCE, ctx -> this.saveValue(item)));
    }

    // FIXME are the usages of the callback ran on the main thread?
    //  because I see a lot of code ran in the callback which should be main thread only while the callback is being called from an async task.
    //  I haven't tested this, but if true you need to be careful about this. Check for any other methods which might do the same mistake.
    public void removeItemAsync(@NotNull AuctionHouseItem item, @NotNull Consumer<@NotNull Boolean> callback) {
        super.removeFromCache(item.getAuctionId());
        final Object id = this.getKeyToId().apply(item.getAuctionId());
        this.taskScheduler.schedule(Tasks.async(INSTANCE, ctx -> {
            final DeleteResult result = this.getDatastore().find(this.getEntityClass())
                    .filter(Filters.eq("_id", id))
                    .delete();
            callback.accept(result.getDeletedCount() == 1);
        }));
    }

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