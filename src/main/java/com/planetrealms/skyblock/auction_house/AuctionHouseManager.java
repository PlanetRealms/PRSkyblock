package com.planetrealms.skyblock.auction_house;

import com.planetrealms.commons.data.DataMapManager;
import com.planetrealms.protocol.auction.ProtocolAuctionItem;
import com.planetrealms.protocol.logging.DebugSourceImpl;
import com.planetrealms.protocol.event.auction.UpstreamAuctionExpiredItemsClaimEvent;
import com.planetrealms.protocol.event.auction.UpstreamAuctionListingCreateEvent;
import com.planetrealms.protocol.event.auction.UpstreamAuctionListingPurchaseEvent;
import com.planetrealms.protocol.event.auction.UpstreamAuctionListingRemoveEvent;
import com.planetrealms.skyblock.player.PRPlayer;
import com.planetrealms.toolkit.task.Tasks;
import org.jetbrains.annotations.NotNull;

import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;

import static com.planetrealms.skyblock.PRSkyblock.DEBUG_LOGGER;
import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

/**
 * Local read cache and RPC facade. PRProxy owns all auction persistence and expiry.
 * Active and expired listings live in separate in-memory maps.
 */
public class AuctionHouseManager extends DataMapManager<UUID, AuctionHouseItem> {
    private final Map<UUID, AuctionHouseItem> expiredItems = new ConcurrentHashMap<>();

    public AuctionHouseManager() {
        super(new ConcurrentHashMap<>());
    }

    public void replaceSnapshot(@NotNull List<ProtocolAuctionItem> items) {
        final Map<UUID, AuctionHouseItem> active = new HashMap<>();
        final Map<UUID, AuctionHouseItem> expired = new HashMap<>();
        for (ProtocolAuctionItem data : items) {
            final AuctionHouseItem item = AuctionHouseItem.fromProtocol(data);
            (data.expired() ? expired : active).put(item.getAuctionId(), item);
        }

        this.set(active);
        this.expiredItems.clear();
        this.expiredItems.putAll(expired);
    }

    public void upsert(@NotNull ProtocolAuctionItem data) {
        final AuctionHouseItem item = AuctionHouseItem.fromProtocol(data);
        this.removeFromCache(item.getAuctionId());
        if (data.expired())
            this.expiredItems.put(item.getAuctionId(), item);
        else
            super.add(item.getAuctionId(), item);
    }

    public boolean addToCache(@NotNull AuctionHouseItem item) {
        return super.add(item.getAuctionId(), item);
    }

    public void removeFromCache(@NotNull UUID auctionId) {
        super.remove(auctionId);
        this.expiredItems.remove(auctionId);
    }

    public @NotNull List<AuctionHouseItem> getExpiredItems(@NotNull UUID sellerId) {
        return this.expiredItems.values().stream()
                .filter(item -> item.getSellerId().equals(sellerId))
                .toList();
    }

    public boolean hasExpired(@NotNull UUID auctionId) {
        return this.expiredItems.containsKey(auctionId);
    }

    public int getCurrentAuctions(@NotNull PRPlayer player) {
        final UUID sellerId = player.getPlayerId();
        return Math.toIntExact(player.getExpiredAuctionItems().size()
                + this.getValues().stream().filter(item -> item.getSellerId().equals(sellerId)).count()
                + this.getExpiredItems(sellerId).size());
    }

    public @NotNull CompletableFuture<Boolean> addItemAsync(@NotNull AuctionHouseItem item) {
        return INSTANCE.getProxyEventBus()
                .postToUpstreamAndWaitForResponse(new UpstreamAuctionListingCreateEvent(item.toProtocol()))
                .exceptionally(ex -> {
                    DEBUG_LOGGER.error(DebugSourceImpl.AUCTION_HOUSE,
                            "Failed to create auction listing " + item.getAuctionId(), ex);
                    return false;
                });
    }

    public void removeItemAsync(@NotNull AuctionHouseItem item, @NotNull Consumer<@NotNull Boolean> callback) {
        this.complete(INSTANCE.getProxyEventBus().postToUpstreamAndWaitForResponse(
                new UpstreamAuctionListingRemoveEvent(item.getAuctionId(), item.getSellerId())), callback);
    }

    public void purchaseItemAsync(@NotNull AuctionHouseItem item, @NotNull UUID buyerId,
                                  @NotNull Consumer<@NotNull Boolean> callback) {
        this.complete(INSTANCE.getProxyEventBus().postToUpstreamAndWaitForResponse(
                new UpstreamAuctionListingPurchaseEvent(item.getAuctionId(), buyerId)), callback);
    }

    /**
     * Claims multiple expired listings in one proxy RPC.
     * The callback receives only successfully claimed IDs and runs on the main thread.
     */
    public void claimExpiredItemsAsync(@NotNull UUID sellerId, @NotNull Collection<UUID> auctionIds,
                                       @NotNull Consumer<@NotNull Set<UUID>> callback) {
        if (auctionIds.isEmpty()) {
            callback.accept(Set.of());
            return;
        }

        INSTANCE.getProxyEventBus().postToUpstreamAndWaitForResponse(
                        new UpstreamAuctionExpiredItemsClaimEvent(sellerId, List.copyOf(auctionIds)))
                .handle((result, ex) -> {
                    if (ex != null) {
                        DEBUG_LOGGER.error(DebugSourceImpl.AUCTION_HOUSE,
                                "Failed to claim expired auctions for " + sellerId, ex);
                        return Set.<UUID>of();
                    }
                    return result == null || result.claimedIds() == null
                            ? Set.<UUID>of()
                            : Set.copyOf(result.claimedIds());
                })
                .thenAccept(claimedIds -> INSTANCE.getTaskScheduler()
                        .schedule(Tasks.sync(INSTANCE, _ -> callback.accept(claimedIds))));
    }

    private void complete(@NotNull CompletableFuture<Boolean> future,
                          @NotNull Consumer<@NotNull Boolean> callback) {
        future.exceptionally(ex -> {
                    DEBUG_LOGGER.error(DebugSourceImpl.AUCTION_HOUSE,
                            "Auction request to PRProxy failed", ex);
                    return false;
                })
                .thenAccept(success -> INSTANCE.getTaskScheduler()
                        .schedule(Tasks.sync(INSTANCE, _ -> callback.accept(Boolean.TRUE.equals(success)))));
    }
}
