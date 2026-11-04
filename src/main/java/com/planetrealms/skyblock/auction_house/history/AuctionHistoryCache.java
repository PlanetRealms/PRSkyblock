package com.planetrealms.skyblock.auction_house.history;

import com.planetrealms.commons.data.DataMapManager;
import com.planetrealms.protocol.auction.ProtocolAuctionHistoryItem;
import org.jetbrains.annotations.NotNullByDefault;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/** Read-only cache synchronized from PRProxy; no backend MongoDB access. */
@NotNullByDefault
public class AuctionHistoryCache extends DataMapManager<UUID, AuctionHistoryItem> {

    public AuctionHistoryCache() {
        super(new ConcurrentHashMap<>());
    }

    public void replaceSnapshot(List<ProtocolAuctionHistoryItem> items) {
        final Map<UUID, AuctionHistoryItem> snapshot = new HashMap<>();
        for (ProtocolAuctionHistoryItem data : items)
            snapshot.put(data.auctionId(), AuctionHistoryItem.fromProtocol(data));
        this.set(snapshot);
    }

    public void upsert(ProtocolAuctionHistoryItem data) {
        final AuctionHistoryItem item = AuctionHistoryItem.fromProtocol(data);
        super.add(item.getAuctionId(), item);
    }
}
