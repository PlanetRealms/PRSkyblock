package com.planetrealms.skyblock.auction_house;

import com.planetrealms.skyblock.server.remote.BackendRequestExecutor;
import com.planetrealms.commons.data.DataMapManager;
import com.planetrealms.protocol.auction.ProtocolAuctionItem;
import com.planetrealms.protocol.logging.DebugSourceImpl;
import com.planetrealms.protocol.communication.auction.AuctionExpiredItemsClaimRequest;
import com.planetrealms.protocol.communication.auction.AuctionListingCreateRequest;
import com.planetrealms.protocol.communication.auction.AuctionListingPurchaseRequest;
import com.planetrealms.protocol.communication.auction.AuctionListingRemoveRequest;
import com.planetrealms.skyblock.player.PRPlayer;
import org.jetbrains.annotations.NotNullByDefault;
import org.jetbrains.annotations.Unmodifiable;

import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;

import static com.planetrealms.skyblock.PRSkyblock.DEBUG_LOGGER;
import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

/**
 * Local read cache and RPC facade. PRProxy owns all auction persistence and expiry.
 * Active and expired listings live in separate in-memory maps.
 */
@NotNullByDefault
public class AuctionHouseCache extends DataMapManager<UUID, AuctionHouseItem> {
    private final BackendRequestExecutor requestExecutor = INSTANCE.getBackendRequestExecutor();
    private final Map<UUID, AuctionHouseItem> expiredItems = new ConcurrentHashMap<>();

    public AuctionHouseCache() {
        super(new ConcurrentHashMap<>());
    }

    public void replaceSnapshot(List<ProtocolAuctionItem> items) {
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

    public void upsert(ProtocolAuctionItem data) {
        final AuctionHouseItem item = AuctionHouseItem.fromProtocol(data);
        this.removeFromCache(item.getAuctionId());
        if (data.expired())
            this.expiredItems.put(item.getAuctionId(), item);
        else
            super.add(item.getAuctionId(), item);
    }

    public void removeFromCache(UUID auctionId) {
        super.remove(auctionId);
        this.expiredItems.remove(auctionId);
    }

    @Unmodifiable
    public List<AuctionHouseItem> getExpiredItems(UUID sellerId) {
        return this.expiredItems.values().stream()
                .filter(item -> item.getSellerId().equals(sellerId))
                .toList();
    }

    public boolean hasExpired(UUID auctionId) {
        return this.expiredItems.containsKey(auctionId);
    }

    public int getCurrentAuctions(PRPlayer player) {
        final UUID sellerId = player.getPlayerId();
        return Math.toIntExact(player.getExpiredAuctionItems().size()
                + this.getValues().stream().filter(item -> item.getSellerId().equals(sellerId)).count()
                + this.getExpiredItems(sellerId).size());
    }

    public CompletableFuture<Boolean> addItem(AuctionHouseItem item) {
        return INSTANCE.getBackendRequestExecutor()
                .requestProxy(new AuctionListingCreateRequest(item.toProtocol()))
                .exceptionally(ex -> {
                    DEBUG_LOGGER.error(
                            DebugSourceImpl.AUCTION_HOUSE,
                            "Failed to create auction listing " + item.getAuctionId(), 
                            ex
                    );
                    return false;
                });
    }

    public CompletableFuture<Boolean> removeItem(AuctionHouseItem item) {
        return requestExecutor.requestProxy(
                        new AuctionListingRemoveRequest(item.getAuctionId(), item.getSellerId())
                )
                .exceptionally(ex -> {
                    DEBUG_LOGGER.error(DebugSourceImpl.AUCTION_HOUSE,
                            "Failed to remove auction listing " + item.getAuctionId(), ex);
                    return false;
                });
    }

    public CompletableFuture<Boolean> purchaseItem(AuctionHouseItem item, UUID buyerId) {
        return requestExecutor.requestProxy(
                new AuctionListingPurchaseRequest(item.getAuctionId(), buyerId)
        );
    }

    /**
     * Claims multiple expired listings in one proxy RPC.
     * The callback receives only successfully claimed IDs and runs on the main thread.
     */
    public CompletableFuture<@Unmodifiable Set<UUID>> claimExpiredItems(UUID sellerId, Collection<UUID> auctionIds) {
        if (auctionIds.isEmpty())
            return CompletableFuture.completedFuture(Set.of());

        return requestExecutor.requestProxy(
                        new AuctionExpiredItemsClaimRequest(sellerId, List.copyOf(auctionIds))
                )
                .handle((result, ex) -> {
                    if (ex != null) {
                        DEBUG_LOGGER.error(
                                DebugSourceImpl.AUCTION_HOUSE,
                                "Failed to claim expired auctions for " + sellerId,
                                ex
                        );
                        return Set.of();
                    }
                    return Set.copyOf(result.claimedIds());
                });
    }
}
