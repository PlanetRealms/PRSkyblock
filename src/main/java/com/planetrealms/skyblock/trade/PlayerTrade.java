package com.planetrealms.skyblock.trade;

import com.planetrealms.protocol.trade.ProtocolPlayerTradeInfo;
import com.planetrealms.skyblock.trade.gui.PlayerTradeGUI;
import com.planetrealms.skyblock.trade.remote.RemoteItemStack;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * This is the player view of a trade.
 * Contains the inventory, items, money offer, and more.
 */
@Getter
@Setter
@RequiredArgsConstructor
public class PlayerTrade {
    private final @NotNull UUID parentTradeId;
    private final @NotNull ProtocolPlayerTradeInfo info;
    private final @NotNull List<@NotNull RemoteItemStack> items = new ArrayList<>();
    private long moneyOffer;
    private boolean accepted;
    private transient @Nullable PlayerTradeGUI tradeInventory;

    public void toggleAccepted() {
        this.accepted = !accepted;
    }
}
