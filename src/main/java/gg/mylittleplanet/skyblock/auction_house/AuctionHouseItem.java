package gg.mylittleplanet.skyblock.auction_house;

import com.google.gson.annotations.JsonAdapter;
import gg.mylittleplanet.commons.utils.TimeUtils;
import gg.mylittleplanet.morphia.annotations.Entity;
import gg.mylittleplanet.morphia.annotations.Id;
import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.skyblock.auction_house.config.AuctionHouseConfig;
import gg.mylittleplanet.toolkit.json.adapter.ItemStackAdapter;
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
        return MLPSkyblock.INSTANCE.getPlayerManager().getPlayerNameByIdSafe(this.getSellerId());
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
