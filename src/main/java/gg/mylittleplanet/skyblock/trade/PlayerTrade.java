package gg.mylittleplanet.skyblock.trade;

import gg.mylittleplanet.skyblock.trade.guis.PlayerTradeGUI;
import gg.mylittleplanet.skyblock.trade.remote.PlayerTradeInfo;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@RequiredArgsConstructor
public class PlayerTrade {

    private final @NotNull PlayerTradeInfo targetInfo;
    private final @NotNull List<@NotNull ItemStack> items;
    private final @NotNull List<@NotNull ItemStack> remoteItems;

    private transient PlayerTradeGUI inventory;

    public PlayerTrade(@NotNull PlayerTradeInfo targetInfo) {
        this(targetInfo, new ArrayList<>(), new ArrayList<>());
    }
}
