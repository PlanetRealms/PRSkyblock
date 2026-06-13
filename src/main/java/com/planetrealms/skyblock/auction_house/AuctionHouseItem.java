package com.planetrealms.skyblock.auction_house;

import com.google.gson.annotations.JsonAdapter;
import com.planetrealms.commons.utils.TimeUtils;
import com.planetrealms.morphia.annotations.Entity;
import com.planetrealms.morphia.annotations.Id;
import com.planetrealms.skyblock.PRSkyblock;
import com.planetrealms.skyblock.auction_house.config.AuctionHouseConfig;
import com.planetrealms.toolkit.json.adapter.ItemStackAdapter;
import lombok.*;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

import java.text.DecimalFormat;
import java.util.Objects;
import java.util.UUID;

@Entity(value = "auctions")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor(access = AccessLevel.PUBLIC)
public class AuctionHouseItem {
    private static final @NotNull DecimalFormat BALANCE_FORMAT = new DecimalFormat(AuctionHouseConfig.DECIMAL_FORMAT.get());

    @Id
    private @NotNull UUID auctionId;
    private @NotNull UUID sellerId;
    private long price;

    @JsonAdapter(ItemStackAdapter.class)
    private @NotNull ItemStack itemStack;

    private long expireTimestamp;

    public @NotNull ItemStack getItemStack() {
        return this.itemStack.clone();
    }

    public boolean isExpired() {
        return System.currentTimeMillis() > this.expireTimestamp;
    }

    public @NotNull String getFormattedPrice() {
        return BALANCE_FORMAT.format(this.price);
    }

    public @NotNull String getFormattedTimeRemaining() {
        return TimeUtils.formatTime((this.getExpireTimestamp() - System.currentTimeMillis()) / 1000L);
    }

    public @NotNull String getSellerName() {
        return PRSkyblock.INSTANCE.getPlayerManager().getPlayerNameByIdSafe(this.getSellerId());
    }

    @Override
    public boolean equals(Object object) {
        if (!(object instanceof AuctionHouseItem that)) return false;
        return Objects.equals(auctionId, that.auctionId);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(auctionId);
    }
}
