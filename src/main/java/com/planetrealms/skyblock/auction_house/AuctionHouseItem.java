package com.planetrealms.skyblock.auction_house;

import com.planetrealms.commons.utils.TimeUtils;
import com.planetrealms.protocol.auction.ProtocolAuctionItem;
import com.planetrealms.skyblock.auction_house.config.AuctionHouseConfig;
import com.planetrealms.toolkit.utils.ItemStackUtils;
import lombok.Getter;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNullByDefault;

import java.text.DecimalFormat;
import java.util.Objects;
import java.util.UUID;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@NotNullByDefault
public class AuctionHouseItem {
    private static final DecimalFormat BALANCE_FORMAT = new DecimalFormat(AuctionHouseConfig.DECIMAL_FORMAT.get());

    private final ProtocolAuctionItem data;
    @Getter
    private final ItemStack itemStack;

    public AuctionHouseItem(UUID auctionId, UUID sellerId, long price, ItemStack itemStack, long expireTimestamp) {
        this.itemStack = itemStack.clone();
        this.data = new ProtocolAuctionItem(
                auctionId, 
                sellerId,
                price,
                ItemStackUtils.toNBTString(this.itemStack), 
                expireTimestamp, 
                false
        );
    }

    private AuctionHouseItem(ProtocolAuctionItem data, ItemStack itemStack) {
        this.data = data;
        this.itemStack = itemStack.clone();
    }

    public static AuctionHouseItem fromProtocol(ProtocolAuctionItem data) {
        return new AuctionHouseItem(
                data,
                Objects.requireNonNull(ItemStackUtils.fromNBTString(data.itemNbt()), "Invalid auction item NBT")
        );
    }

    public ProtocolAuctionItem toProtocol() {
        return this.data;
    }

    public AuctionHouseItem withExpireTimestamp(long expireTimestamp) {
        return new AuctionHouseItem(
                new ProtocolAuctionItem(
                        this.getAuctionId(), 
                        this.getSellerId(), 
                        this.getPrice(),
                        this.data.itemNbt(),
                        expireTimestamp, 
                        this.data.expired()
                ),
                this.itemStack
        );
    }

    public UUID getAuctionId() {
        return this.data.auctionId();
    }

    public UUID getSellerId() {
        return this.data.sellerId();
    }

    public long getPrice() {
        return this.data.price();
    }

    public long getExpireTimestamp() {
        return this.data.expireTimestamp();
    }

    public boolean isExpired() {
        return System.currentTimeMillis() > this.getExpireTimestamp();
    }

    public String getFormattedPrice() {
        return BALANCE_FORMAT.format(this.getPrice());
    }

    public String getFormattedTimeRemaining() {
        return TimeUtils.formatTime((this.getExpireTimestamp() - System.currentTimeMillis()) / 1000L);
    }

    public String getSellerName() {
        return INSTANCE.getPlayerManager().getPlayerNameByIdSafe(this.getSellerId());
    }

    @Override
    public boolean equals(Object object) {
        if (!(object instanceof AuctionHouseItem that))
            return false;
        return this.getAuctionId().equals(that.getAuctionId());
    }

    @Override
    public int hashCode() {
        return this.getAuctionId().hashCode();
    }
}
