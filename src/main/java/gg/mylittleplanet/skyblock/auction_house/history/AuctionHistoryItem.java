package gg.mylittleplanet.skyblock.auction_house.history;

import com.google.gson.annotations.JsonAdapter;
import gg.mylittleplanet.morphia.annotations.Entity;
import gg.mylittleplanet.morphia.annotations.Id;
import gg.mylittleplanet.skyblock.auction_house.config.AuctionHouseConfig;
import gg.mylittleplanet.toolkit.json.adapter.ItemStackAdapter;
import gg.mylittleplanet.toolkit.utils.TimeUtils;
import lombok.*;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.text.DecimalFormat;
import java.util.UUID;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@Entity(value = "auction_history")
@Getter
@AllArgsConstructor
@NoArgsConstructor(access = AccessLevel.PACKAGE)
public class AuctionHistoryItem {
    private static final int EXPIRE_TIME = AuctionHouseConfig.KEEP_HISTORY_TIME.getValue();
    private static final DecimalFormat BALANCE_FORMAT = new DecimalFormat(AuctionHouseConfig.DECIMAL_FORMAT.getValue());

    @Id
    private @NotNull UUID auctionId;
    private @NotNull UUID sellerId;
    private @NotNull UUID buyerId;
    private long price;

    @JsonAdapter(ItemStackAdapter.class)
    private @NotNull ItemStack itemStack;

    private long soldTimestamp;

    public boolean isExpired() {
        return System.currentTimeMillis() - this.soldTimestamp > EXPIRE_TIME;
    }

    public @NotNull String getFormattedPrice() {
        return BALANCE_FORMAT.format(this.price);
    }

    public @Nullable String getSellerName() {
        return INSTANCE.getPlayerManager().getPlayerNameById(this.getSellerId());
    }

    public @Nullable String getBuyerName() {
        return INSTANCE.getPlayerManager().getPlayerNameById(this.getBuyerId());
    }

    public @NotNull String getTimeSoldString() {
        return TimeUtils.formatTime((System.currentTimeMillis() - this.soldTimestamp) / 1000L);
    }
}
