package gg.mylittleplanet.skyblock.auction_house;

import com.google.gson.annotations.JsonAdapter;
import gg.mylittleplanet.morphia.annotations.Entity;
import gg.mylittleplanet.morphia.annotations.Id;
import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.skyblock.auction_house.config.AuctionHouseConfig;
import gg.mylittleplanet.toolkit.json.adapter.ItemStackAdapter;
import gg.mylittleplanet.toolkit.utils.TimeUtils;
import lombok.*;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.text.DecimalFormat;
import java.util.Objects;
import java.util.UUID;

@Entity(value = "auctions")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor(access = AccessLevel.PACKAGE)
public class AuctionHouseItem {

    private static final DecimalFormat BALANCE_FORMAT = new DecimalFormat(AuctionHouseConfig.DECIMAL_FORMAT.getValue());

    @Id
    private @NotNull UUID auctionId;
    private @NotNull UUID sellerId;
    private long price;

    @JsonAdapter(ItemStackAdapter.class)
    private @NotNull ItemStack itemStack;

    private long expireTimestamp;

    public boolean isExpired() {
        return System.currentTimeMillis() > this.expireTimestamp;
    }

    public @NotNull String getFormattedPrice() {
        return BALANCE_FORMAT.format(this.price);
    }

    public @NotNull String getFormattedTimeRemaining() {
        return TimeUtils.formatTime((this.getExpireTimestamp() - System.currentTimeMillis()) / 1000L);
    }

    public @Nullable String getSellerName() {
        return MLPSkyblock.INSTANCE.getPlayerManager().getPlayerNameById(this.getSellerId());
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
