package gg.mylittleplanet.skyblock.auction_house.history;

import com.google.gson.annotations.JsonAdapter;
import gg.mylittleplanet.commons.utils.TimeUtils;
import gg.mylittleplanet.morphia.annotations.Entity;
import gg.mylittleplanet.morphia.annotations.Id;
import gg.mylittleplanet.skyblock.auction_house.config.AuctionHouseConfig;
import gg.mylittleplanet.toolkit.json.adapter.ItemStackAdapter;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

import java.text.DecimalFormat;
import java.util.UUID;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@Entity(value = "auction.history")
@Getter
@AllArgsConstructor
@NoArgsConstructor(access = AccessLevel.PUBLIC)
public class AuctionHistoryItem {
    private static final int EXPIRE_TIME = AuctionHouseConfig.KEEP_HISTORY_TIME.get();
    private static final @NotNull DecimalFormat BALANCE_FORMAT = new DecimalFormat(AuctionHouseConfig.DECIMAL_FORMAT.get());

    @Id
    private @NotNull UUID auctionId;
    private @NotNull UUID sellerId;
    private @NotNull UUID buyerId;
    private long price;

    @JsonAdapter(ItemStackAdapter.class)
    private @NotNull ItemStack itemStack;

    private long soldTimestamp;

    public @NotNull ItemStack getItemStack() {
        return this.itemStack.clone();
    }

    public boolean isExpired() {
        return System.currentTimeMillis() - this.soldTimestamp > EXPIRE_TIME;
    }

    public @NotNull String getFormattedPrice() {
        return BALANCE_FORMAT.format(this.price);
    }

    public @NotNull String getSellerName() {
        return INSTANCE.getPlayerManager().getPlayerNameByIdSafe(this.getSellerId());
    }

    public @NotNull String getBuyerName() {
        return INSTANCE.getPlayerManager().getPlayerNameByIdSafe(this.getBuyerId());
    }

    public @NotNull String getTimeSoldString() {
        return TimeUtils.formatTime((System.currentTimeMillis() - this.soldTimestamp) / 1000L);
    }
}
