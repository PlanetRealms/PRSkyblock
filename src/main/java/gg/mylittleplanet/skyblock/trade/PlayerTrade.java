package gg.mylittleplanet.skyblock.trade;

import gg.mylittleplanet.skyblock.trade.guis.PlayerTradeGUI;
import gg.mylittleplanet.skyblock.trade.remote.PlayerTradeInfo;
import lombok.Getter;
import lombok.Setter;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
public class PlayerTrade {

    private final @NotNull PlayerTradeInfo targetInfo;
    private final @NotNull List<@NotNull ItemStack> items;
    private final @NotNull List<@NotNull ItemStack> remoteItems;

    private transient PlayerTradeGUI inventory;

    public PlayerTrade(@NotNull PlayerTradeInfo targetInfo) {
        this(targetInfo, new ArrayList<>(), new ArrayList<>());
    }

    public PlayerTrade(@NotNull PlayerTradeInfo targetInfo,
                       @NotNull List<@NotNull ItemStack> items,
                       @NotNull List<@NotNull ItemStack> remoteItems) {
        this.targetInfo = targetInfo;
        this.items = items;
        this.remoteItems = remoteItems;
    }
}
