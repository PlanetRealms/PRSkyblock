package com.planetrealms.skyblock.auction_house.history;

import com.planetrealms.commons.utils.TimeUtils;
import com.planetrealms.protocol.auction.ProtocolAuctionHistoryItem;
import com.planetrealms.skyblock.auction_house.config.AuctionHouseConfig;
import com.planetrealms.toolkit.utils.ItemStackUtils;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNullByDefault;

import java.text.DecimalFormat;
import java.util.Objects;
import java.util.UUID;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@NotNullByDefault
public class AuctionHistoryItem {
    private static final int EXPIRE_TIME = AuctionHouseConfig.KEEP_HISTORY_TIME.get();
    private static final DecimalFormat BALANCE_FORMAT = new DecimalFormat(AuctionHouseConfig.DECIMAL_FORMAT.get());

    private final ProtocolAuctionHistoryItem data;
    private final ItemStack itemStack;

    private AuctionHistoryItem(ProtocolAuctionHistoryItem data) {
        this.data = data;
        this.itemStack = Objects.requireNonNull(
                ItemStackUtils.fromNBTString(data.itemNbt()), "Invalid history item NBT"
        );
    }

    public static AuctionHistoryItem fromProtocol(ProtocolAuctionHistoryItem data) {
        return new AuctionHistoryItem(data);
    }

    public UUID getAuctionId() {
        return this.data.auctionId();
    }

    public UUID getSellerId() {
        return this.data.sellerId();
    }

    public UUID getBuyerId() {
        return this.data.buyerId();
    }

    public long getPrice() {
        return this.data.price();
    }

    public long getSoldTimestamp() {
        return this.data.soldTimestamp();
    }

    public ItemStack getItemStack() {
        return this.itemStack.clone();
    }

    public boolean isExpired() {
        return System.currentTimeMillis() - this.getSoldTimestamp() > EXPIRE_TIME;
    }

    public String getFormattedPrice() {
        return BALANCE_FORMAT.format(this.getPrice());
    }

    public String getSellerName() {
        return INSTANCE.getPlayerManager().getPlayerNameByIdSafe(this.getSellerId());
    }

    public String getBuyerName() {
        return INSTANCE.getPlayerManager().getPlayerNameByIdSafe(this.getBuyerId());
    }

    public String getTimeSoldString() {
        return TimeUtils.formatTime((System.currentTimeMillis() - this.getSoldTimestamp()) / 1000L);
    }
}
