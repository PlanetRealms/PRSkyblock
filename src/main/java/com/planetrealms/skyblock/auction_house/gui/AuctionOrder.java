package com.planetrealms.skyblock.auction_house.gui;

import com.planetrealms.commons.utils.ColorUtils;
import com.planetrealms.skyblock.auction_house.AuctionHouseItem;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.jetbrains.annotations.NotNullByDefault;

import java.util.Comparator;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Getter
@RequiredArgsConstructor
@NotNullByDefault
public enum AuctionOrder {
    NAME("Name"),
    MATERIAL("Material"),
    SELLER("Seller"),
    NEWEST("Newest"),
    OLDEST("Oldest"),
    MOST_EXPENSIVE("Most Expensive"),
    LEAST_EXPENSIVE("Least Expensive");

    private final String displayName;

    public Comparator<AuctionHouseItem> comparator() {
        final Map<UUID, String> sellers = new HashMap<>();
        return switch (this) {
            case NAME -> Comparator.comparing(
                    // FIXMe the displayName is sus t me. Can't it be an empty component with just styling? Shouldn't we use the toolkit approach instead?
                    //  test this out. It is used multiple times as well
                    item -> ColorUtils.stripColor(item.getItemStack().displayName()),
                    String.CASE_INSENSITIVE_ORDER
            );
            case MATERIAL -> Comparator.comparing(item -> item.getItemStack().getType().name());
            case SELLER -> Comparator.comparing(
                    item -> sellers.computeIfAbsent(item.getSellerId(), _ -> item.getSellerName()),
                    String.CASE_INSENSITIVE_ORDER
            );
            case NEWEST -> Comparator.comparingLong(AuctionHouseItem::getExpireTimestamp).reversed();
            case OLDEST -> Comparator.comparingLong(AuctionHouseItem::getExpireTimestamp);
            case MOST_EXPENSIVE -> Comparator.comparingLong(AuctionHouseItem::getPrice).reversed();
            case LEAST_EXPENSIVE -> Comparator.comparingLong(AuctionHouseItem::getPrice);
        };
    }
}
