package gg.mylittleplanet.skyblock.trade.gui;

import gg.mylittleplanet.IF.gui.GuiItem;
import gg.mylittleplanet.IF.pane.OutlinePane;
import gg.mylittleplanet.IF.pane.Pane;
import gg.mylittleplanet.IF.pane.StaticPane;
import gg.mylittleplanet.IF.pane.util.Mask;
import gg.mylittleplanet.IF.pane.util.Slot;
import gg.mylittleplanet.skyblock.config.MLPMessages;
import gg.mylittleplanet.skyblock.gui.ConfigChestInventory;
import gg.mylittleplanet.skyblock.gui.GUIConfig;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import gg.mylittleplanet.skyblock.trade.PlayerTrade;
import gg.mylittleplanet.skyblock.trade.TradeManager;
import gg.mylittleplanet.skyblock.trade.remote.RemoteItemStack;
import gg.mylittleplanet.toolkit.task.TaskScheduler;
import gg.mylittleplanet.toolkit.task.Tasks;
import gg.mylittleplanet.toolkit.utils.ColorUtils;
import lombok.Setter;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.Collection;
import java.util.UUID;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

public class PlayerTradeGUI extends ConfigChestInventory {

    private final PlayerTradeConfigGUI tradeConfig;
    private final TaskScheduler taskScheduler = INSTANCE.getTaskScheduler();
    private final TradeManager tradeManager = INSTANCE.getTradeManager();
    private final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();

    private final OutlinePane sourcePane;
    private final OutlinePane targetPane;

    private final StaticPane optionsPane;
    private final int maxItems;

    private final @NotNull Player player;
    private final @NotNull PlayerTrade trade;
    @Setter
    private boolean closeable = false;

    public PlayerTradeGUI(@NotNull Player player, @NotNull PlayerTrade trade) {
        super(
                "player_trade",
                Placeholder.parsed("player", player.getName()),
                Placeholder.parsed("other", trade.getTargetInfo().playerName())
        );

        this.tradeConfig = (PlayerTradeConfigGUI) super.config;
        this.player = player;
        this.trade = trade;

        this.sourcePane = new OutlinePane(0, 0, 9, this.getRows());
        this.sourcePane.applyMask(new Mask(this.tradeConfig.getLeftPattern()));

        this.targetPane = new OutlinePane(0, 0, 9, this.getRows());
        this.targetPane.applyMask(new Mask(this.tradeConfig.getRightPattern()));

        this.optionsPane = new StaticPane(0, 0, 9, this.getRows(), Pane.Priority.HIGH);
        this.maxItems = this.tradeConfig.getMaxTradeItems();

        this.initialize();
    }


    @Override
    protected void fill() {
        this.setOnClose(event -> {
            if (!this.tradeManager.has(this.player.getUniqueId()) || this.closeable) return;
            if (Bukkit.isStopping()) return;
            this.taskScheduler.schedule(Tasks.sync(INSTANCE, ctx ->
                    this.trade.getInventory().show(this.player)
            ));
        });

        this.redraw();
        this.resetCountdown();

        this.setButton(this.optionsPane, "cancel", new TagResolver[0], event -> {
            this.player.sendMessage(ColorUtils.color(MLPMessages.TRADE_CANCELLED.get()));
            this.tradeManager.cancelTrade(this.trade);

            this.tradeManager.givePlayerItems(player, trade.getItems());

            this.taskScheduler.schedule(Tasks.sync(INSTANCE, ctx ->
                    player.closeInventory(InventoryCloseEvent.Reason.PLUGIN)
            ));
        });

        this.addPane(this.patternPane);
        this.addPane(this.sourcePane);
        this.addPane(this.targetPane);
        this.addPane(this.optionsPane);

        this.setOnBottomClick(event -> {
            final ItemStack itemStack = event.getCurrentItem();
            if (itemStack == null) return;

            if (this.trade.isLocalAccept()) return;

            if (this.trade.getItems().size() >= this.maxItems) return;

            final RemoteItemStack clone = new RemoteItemStack(UUID.randomUUID(), itemStack.clone());
            this.trade.getItems().add(clone);
            this.tradeManager.addItem(this.trade, clone);

            itemStack.setAmount(0);

            this.redraw();
        });
    }

    public void redraw() {
        this.sourcePane.clear();
        this.targetPane.clear();

        this.setButton(
                this.optionsPane,
                this.trade.isLocalAccept() ? "local_accepted" : "local_waiting",
                new TagResolver[0],
                event -> {
                    this.trade.toggleLocalAccept();
                    this.tradeManager.setAccepted(this.trade);
                    this.redraw();
                });

        this.setButton(
                this.optionsPane,
                this.trade.isRemoteAccept() ? "remote_accepted" : "remote_waiting",
                new TagResolver[] {
                        Placeholder.parsed("player", this.trade.getTargetInfo().playerName())
                },
                event -> {}
        );

        for (@NotNull RemoteItemStack itemStack : new ArrayList<>(this.trade.getItems()))
            this.sourcePane.addItem(this.getLocalItem(itemStack));

        for (@NotNull RemoteItemStack itemStack : new ArrayList<>(this.trade.getRemoteItems()))
            this.targetPane.addItem(this.getRemoteItem(itemStack));

        this.update();
    }

    public void resetCountdown() {
        this.setCountdown(5);
    }

    public void setCountdown(int countdown) {
        final GUIConfig.GUIButton button = this.config.getItems().get("countdown");
        this.optionsPane.addItem(new GuiItem(button.itemBuilder().clone()
                        .setTagResolvers(
                                Placeholder.parsed("time", countdown + "")
                        )
                        .builder()
                        .amount(countdown)
                        .hideFlags()
                        .build()
                ),
                Slot.fromIndex(button.slot())
        );

        this.update();
    }

    public void setRemoteAccept(boolean remoteAccept) {
        this.trade.setRemoteAccept(remoteAccept);
        this.redraw();
    }

    public void addRemoteItem(@NotNull RemoteItemStack itemStack) {
        this.trade.getRemoteItems().add(itemStack);
        this.redraw();
    }

    public void removeRemoteItem(@NotNull UUID uniqueId) {
        this.trade.getRemoteItems().removeIf(item -> item.uniqueId().equals(uniqueId));
        this.redraw();
    }

    private @NotNull GuiItem getLocalItem(@NotNull RemoteItemStack itemStack) {
        return new GuiItem(itemStack.itemStack(), event -> {
            if (this.trade.isLocalAccept()) return;

            this.trade.getItems().remove(itemStack);
            this.tradeManager.removeItem(this.trade, itemStack);

            final Collection<ItemStack> unAdded = this.player.getInventory().addItem(itemStack.itemStack()).values();
            if (!unAdded.isEmpty()) {
                final MLPPlayer mlpPlayer = this.playerManager.getFromCache(this.player.getUniqueId());
                mlpPlayer.addLostItems(unAdded.toArray(ItemStack[]::new));
            }

            this.redraw();
        });
    }

    private @NotNull GuiItem getRemoteItem(@NotNull RemoteItemStack itemStack) {
        return new GuiItem(itemStack.itemStack());
    }

}
