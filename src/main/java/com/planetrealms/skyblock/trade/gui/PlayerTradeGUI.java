package com.planetrealms.skyblock.trade.gui;

import com.planetrealms.IF.gui.GuiItem;
import com.planetrealms.toolkit.gui.button.GuiButton;
import com.planetrealms.IF.pane.OutlinePane;
import com.planetrealms.IF.pane.Pane;
import com.planetrealms.IF.pane.StaticPane;
import com.planetrealms.IF.pane.util.Mask;
import com.planetrealms.IF.pane.util.Slot;
import com.planetrealms.commons.utils.ColorUtils;
import com.planetrealms.skyblock.config.PRMessages;
import com.planetrealms.protocol.logging.DebugSourceImpl;
import com.planetrealms.skyblock.economy.PREconomyType;
import com.planetrealms.skyblock.gui.ConfigChestGUI;
import com.planetrealms.skyblock.gui.GUIConfig;
import com.planetrealms.skyblock.player.PRPlayerManager;
import com.planetrealms.skyblock.trade.PlayerTrade;
import com.planetrealms.skyblock.trade.Trade;
import com.planetrealms.skyblock.trade.TradeManager;
import com.planetrealms.skyblock.trade.remote.RemoteItemStack;
import com.planetrealms.toolkit.callback.ChatCallback;
import com.planetrealms.toolkit.task.TaskScheduler;
import com.planetrealms.toolkit.task.Tasks;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNullByDefault;

import java.util.*;

import static com.planetrealms.skyblock.PRSkyblock.DEBUG_LOGGER;
import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@NotNullByDefault
public class PlayerTradeGUI extends ConfigChestGUI {
    private final TaskScheduler taskScheduler = INSTANCE.getTaskScheduler();
    private final TradeManager tradeManager = INSTANCE.getTradeManager();
    private final PRPlayerManager playerManager = INSTANCE.getPlayerManager();

    private final PlayerTradeConfigGUI tradeConfig;

    private final OutlinePane sourcePane;
    private final OutlinePane targetPane;

    private final StaticPane optionsPane;
    private final int maxItems;

    private final Player player;
    private final Trade trade;
    private final PlayerTrade localTradeInstance;
    private final PlayerTrade remoteTradeInstance;
    private boolean awaitingMoneyInput;
    private boolean pendingMutation;

    public PlayerTradeGUI(Player player, PlayerTrade localTradeInstance) {
        super("player_trade");

        this.tradeConfig = (PlayerTradeConfigGUI) super.config;
        this.player = player;
        this.trade = this.tradeManager.get(localTradeInstance.getParentTradeId());
        this.localTradeInstance = localTradeInstance;
        this.remoteTradeInstance = this.trade.getOpposingInstance(player.getUniqueId());

        this.sourcePane = new OutlinePane(9, this.getRows());
        this.sourcePane.applyMask(new Mask(this.tradeConfig.getLeftPattern()));

        this.targetPane = new OutlinePane(9, this.getRows());
        this.targetPane.applyMask(new Mask(this.tradeConfig.getRightPattern()));

        this.optionsPane = new StaticPane(9, this.getRows(), Pane.Priority.HIGH);
        this.maxItems = this.tradeConfig.getMaxTradeItems();

        this.addResolver(Placeholder.parsed("player", player.getName()));
        this.addResolver(Placeholder.parsed("other", this.remoteTradeInstance.getInfo().playerName()));

        this.initialize();
    }


    @Override
    protected void fill() {
        this.setOnClose(_ -> {
            if (Bukkit.isStopping() || this.trade.isCompleted() || this.awaitingMoneyInput) return;

            if (this.localTradeInstance.isAccepted()) {
                this.taskScheduler.schedule(Tasks.sync(INSTANCE, _ -> {
                    if (this.isTradeActive()) this.show(player);
                }));
                return;
            }

            this.cancelTrade();
        });

        this.addPane(Slot.fromIndex(0), this.sourcePane);
        this.addPane(Slot.fromIndex(0), this.targetPane);
        this.addPane(Slot.fromIndex(0), this.optionsPane);

        this.redraw();
        this.resetCountdown();

        this.setOnBottomClick(event -> {
            final ItemStack itemStack = event.getCurrentItem();
            if (itemStack == null) return;

            if (this.pendingMutation || this.localTradeInstance.isAccepted()
                    || this.localTradeInstance.getItems().size() >= this.maxItems)
                return;

            final RemoteItemStack reserved = new RemoteItemStack(UUID.randomUUID(), itemStack.clone());
            itemStack.setAmount(0);
            this.pendingMutation = true;
            this.tradeManager.addLocalItem(this.trade, player.getUniqueId(), reserved)
                    .whenComplete((_, error) -> this.taskScheduler.schedule(Tasks.sync(INSTANCE, _ -> {
                        this.pendingMutation = false;
                        if (error != null)
                            DEBUG_LOGGER.error(
                                    DebugSourceImpl.PLAYER_TRADE, 
                                    player,
                                    "Could not add item to trade " + this.trade.getTradeId(), 
                                    error
                            );
                        if (this.isTradeActive())
                            this.redraw();
                    })));
            this.redraw();
        });
    }

    public void redraw() {
        this.sourcePane.clear();
        this.targetPane.clear();

        this.setButton(
                this.optionsPane,
                this.localTradeInstance.isAccepted() ? "local_accepted" : "local_waiting",
                new TagResolver[0],
                _ -> {
                    if (this.pendingMutation || !this.isTradeActive())
                        return;
                    this.pendingMutation = true;
                    this.tradeManager.communicateTradeAccepted(this.localTradeInstance)
                            .whenComplete((_, error) -> this.taskScheduler.schedule(Tasks.sync(INSTANCE, _ -> {
                                this.pendingMutation = false;
                                if (error != null)
                                    DEBUG_LOGGER.error(
                                            DebugSourceImpl.PLAYER_TRADE, 
                                            this.player,
                                            "Could not accept trade " + this.trade.getTradeId(), 
                                            error
                                    );
                                if (this.isTradeActive())
                                    this.redraw();
                            })));
                });

        this.setButton(
                this.optionsPane,
                this.remoteTradeInstance.isAccepted() ? "remote_accepted" : "remote_waiting",
                new TagResolver[0],
                _ -> {
                }
        );

        for (RemoteItemStack itemStack : new ArrayList<>(this.localTradeInstance.getItems()))
            this.sourcePane.addItem(this.getLocalItem(itemStack));

        for (RemoteItemStack itemStack : new ArrayList<>(this.remoteTradeInstance.getItems()))
            this.targetPane.addItem(this.getRemoteItem(itemStack));

        this.setButton(
                this.optionsPane,
                "local_money",
                new TagResolver[]{
                        Placeholder.parsed("money", this.localTradeInstance.getMoneyOffer() + "")
                },
                _ -> {
                    if (this.pendingMutation || this.localTradeInstance.isAccepted()) return;

                    final long playerBalance = PREconomyType.MONEY.getBalance(this.player.getUniqueId());

                    this.player.sendMessage(ColorUtils.color(PRMessages.TRADE_MONEY_OFFER_PROMPT.get()));

                    this.taskScheduler.schedule(Tasks.sync(INSTANCE, _ -> {
                        if (!this.isTradeActive()) return;

                        this.awaitingMoneyInput = true;
                        this.player.closeInventory(InventoryCloseEvent.Reason.PLUGIN);

                        new ChatCallback<>(ChatCallback.Parser.FORMATTED_LONG, this.player)
                                .onCondition(moneyAmount -> {
                                    if (moneyAmount <= 0) {
                                        this.player.sendMessage(ColorUtils.color(PRMessages.POSITIVE_NUMBER.get()));
                                        INSTANCE.getSounds().get("positive-number").play(this.player);
                                        return false;
                                    }

                                    final long currentOffer = this.localTradeInstance.getMoneyOffer();
                                    if (moneyAmount - currentOffer > playerBalance) {
                                        this.player.sendMessage(ColorUtils.color(PRMessages.TRADE_NOT_ENOUGH_MONEY.get()));
                                        INSTANCE.getSounds().get("positive-number").play(this.player);
                                        return false;
                                    }

                                    return true;
                                })
                                .onFail(amountStr -> {
                                    this.player.sendMessage(ColorUtils.color(
                                            PRMessages.NOT_VALID_NUMBER.get(),
                                            Placeholder.parsed("input", amountStr)
                                    ));
                                    INSTANCE.getSounds().get("not-valid-number").play(this.player);
                                    this.taskScheduler.schedule(Tasks.sync(INSTANCE, _ -> this.reopenAfterMoneyInput()));
                                })
                                .onCancel(() -> {
                                    this.player.sendMessage(ColorUtils.color(PRMessages.TRADE_MONEY_OFFER_CANCELLED.get()));
                                    this.taskScheduler.schedule(Tasks.sync(INSTANCE, _ -> this.reopenAfterMoneyInput()));
                                })
                                .onSuccess(moneyAmount ->
                                        this.taskScheduler.schedule(Tasks.sync(INSTANCE, _ -> {
                                            if (!this.isTradeActive() || this.localTradeInstance.isAccepted()) {
                                                this.awaitingMoneyInput = false;
                                                return;
                                            }

                                            this.pendingMutation = true;
                                            this.tradeManager.changeMoneyOffer(
                                                    this.trade, this.player.getUniqueId(), moneyAmount
                                            ).whenComplete((success, error) ->
                                                    this.taskScheduler.schedule(Tasks.sync(INSTANCE, _ -> {
                                                        this.pendingMutation = false;
                                                        if (error != null || !Boolean.TRUE.equals(success))
                                                            DEBUG_LOGGER.error(DebugSourceImpl.PLAYER_TRADE, this.player,
                                                                    "Failed to change money offer in trade " + this.trade.getTradeId(),
                                                                    error);
                                                        this.reopenAfterMoneyInput();
                                                    }))
                                            );
                                        }))
                                )
                                .display();
                    }));
                }
        );

        this.setButton(
                this.optionsPane,
                "remote_money",
                new TagResolver[]{
                        Placeholder.parsed("money", this.remoteTradeInstance.getMoneyOffer() + "")
                },
                _ -> {
                }
        );

        this.update();
    }

    private boolean isTradeActive() {
        return this.player.isOnline()
                && !this.trade.isCompleted()
                && this.tradeManager.get(this.trade.getTradeId()) == this.trade;
    }

    private void reopenAfterMoneyInput() {
        this.awaitingMoneyInput = false;
        if (!this.isTradeActive()) return;

        this.redraw();
        this.show(this.player);
    }

    private void cancelTrade() {
        this.taskScheduler.schedule(Tasks.sync(INSTANCE, _ -> {
            if (this.trade.isCompleted()) return;

            this.player.sendMessage(ColorUtils.color(
                    PRMessages.TRADE_CANCELLED.get(),
                    Placeholder.parsed("player", this.player.getName())
            ));
            this.tradeManager.cancelTrade(this.trade, this.player.getUniqueId());
        }));
    }

    public void resetCountdown() {
        this.setCountdown(5);
    }

    public void setCountdown(int countdown) {
        INSTANCE.getSounds().get("trade-gui-tick").play(this.player);
        final GUIConfig.GUIButton button = this.items.get("countdown");

        final GuiItem guiItem = GuiButton.of(button.itemBuilder().clone()
                .setTagResolvers(
                        Placeholder.parsed("time", countdown + "")
                )
                .builder()
                .amount(countdown)
                .hideFlags()
        );

        for (int slot : button.slots())
            this.optionsPane.addItem(guiItem, Slot.fromIndex(slot));

        this.update();
    }

    private GuiItem getLocalItem(RemoteItemStack itemStack) {
        return new GuiItem(itemStack.itemStack(), _ -> {
            if (this.pendingMutation || this.localTradeInstance.isAccepted())
                return;

            this.pendingMutation = true;
            this.tradeManager.removeLocalItem(this.trade, this.player.getUniqueId(), itemStack)
                    .whenComplete((success, error) -> this.taskScheduler.schedule(Tasks.sync(INSTANCE, _ -> {
                        this.pendingMutation = false;
                        if (error != null || !Boolean.TRUE.equals(success))
                            DEBUG_LOGGER.error(DebugSourceImpl.PLAYER_TRADE, this.player,
                                    "Failed to remove item from trade " + this.trade.getTradeId(), error);
                        if (this.isTradeActive())
                            this.redraw();
                    })));
        });
    }

    private GuiItem getRemoteItem(RemoteItemStack itemStack) {
        return new GuiItem(itemStack.itemStack());
    }

}
