package gg.mylittleplanet.skyblock.auctionhouse;

import gg.mylittleplanet.morphia.annotations.Entity;
import gg.mylittleplanet.morphia.annotations.Id;
import gg.mylittleplanet.skyblock.MLPSkyblock;
import lombok.*;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

import java.text.DecimalFormat;
import java.util.UUID;

@Entity(value = "auctions")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor(access = AccessLevel.PACKAGE)
public class AuctionHouseItem {

    private static final DecimalFormat BALANCE_FORMAT = new DecimalFormat("###,###.##");

    @Id
    private @NotNull UUID auctionId;
    private @NotNull UUID seller;
    private long price;
    private @NotNull ItemStack itemStack;
    private long expireTimestamp;

    public boolean isExpired() {
        return System.currentTimeMillis() > this.expireTimestamp;
    }

    public @NotNull String getFormattedPrice() {
        return BALANCE_FORMAT.format(this.price);
    }

    public @NotNull String getSellerName() {
        return MLPSkyblock.INSTANCE.getPlayerManager().getPlayerNameById(this.getSeller());
    }
}
