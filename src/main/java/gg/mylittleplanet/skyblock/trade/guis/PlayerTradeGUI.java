package gg.mylittleplanet.skyblock.trade.guis;

import gg.mylittleplanet.IF.adventuresupport.ComponentHolder;
import gg.mylittleplanet.IF.gui.GuiItem;
import gg.mylittleplanet.IF.gui.type.ChestGui;
import gg.mylittleplanet.IF.pane.OutlinePane;
import gg.mylittleplanet.skyblock.trade.PlayerTrade;
import gg.mylittleplanet.skyblock.trade.TradeManager;
import gg.mylittleplanet.toolkit.utils.ColorUtils;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

public class PlayerTradeGUI extends ChestGui {

    private final TradeManager tradeManager = INSTANCE.getTradeManager();
    private final OutlinePane sourcePane = new OutlinePane(0, 0, 4, 4);
    private final OutlinePane targetPane = new OutlinePane(5, 0, 4, 4);

    private final @NotNull Player player;
    private final @NotNull PlayerTrade trade;
    public PlayerTradeGUI(@NotNull Player player, @NotNull PlayerTrade trade) {
        super(6, ComponentHolder.of(ColorUtils.color(player.getName() + " | " + trade.getTargetInfo().playerName())));
        this.player = player;
        this.trade = trade;
        this.initialize();
    }

    private void initialize() {
        this.setOnGlobalClick(event -> event.setCancelled(true));

        this.redraw();
        this.addPane(this.sourcePane);
        this.addPane(this.targetPane);

        this.setOnBottomClick(event -> {
            final ItemStack itemStack = event.getCurrentItem();
            if (itemStack == null) return;

            final ItemStack clone = itemStack.clone();
            this.trade.getItems().add(clone);
            this.tradeManager.addItem(this.trade, clone);

            itemStack.setAmount(0);

            this.redraw();
        });
    }

    public void redraw() {
        this.sourcePane.clear();
        this.targetPane.clear();

        for (ItemStack itemStack : new ArrayList<>(this.trade.getItems()))
            this.sourcePane.addItem(this.getLocalItem(itemStack));

        for (ItemStack itemStack : new ArrayList<>(this.trade.getRemoteItems()))
            this.targetPane.addItem(this.getRemoteItem(itemStack));

        this.update();
    }

    public void addRemoteItem(@NotNull ItemStack itemStack) {
        this.trade.getRemoteItems().add(itemStack);
        this.redraw();
    }

    private @NotNull GuiItem getLocalItem(@NotNull ItemStack itemStack) {
        return new GuiItem(itemStack, event -> this.trade.getItems().remove(itemStack));
    }

    private @NotNull GuiItem getRemoteItem(@NotNull ItemStack itemStack) {
        return new GuiItem(itemStack);
    }
}
