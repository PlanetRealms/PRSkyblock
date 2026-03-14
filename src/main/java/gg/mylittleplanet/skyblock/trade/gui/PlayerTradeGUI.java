package gg.mylittleplanet.skyblock.trade.gui;

import gg.mylittleplanet.IF.gui.GuiItem;
import gg.mylittleplanet.toolkit.gui.button.GuiButton;
import gg.mylittleplanet.IF.pane.OutlinePane;
import gg.mylittleplanet.IF.pane.Pane;
import gg.mylittleplanet.IF.pane.StaticPane;
import gg.mylittleplanet.IF.pane.util.Mask;
import gg.mylittleplanet.IF.pane.util.Slot;
import gg.mylittleplanet.commons.utils.ColorUtils;
import gg.mylittleplanet.skyblock.config.MLPMessages;
import gg.mylittleplanet.skyblock.economy.MLPEconomyType;
import gg.mylittleplanet.skyblock.economy.context.EconomyAction;
import gg.mylittleplanet.skyblock.economy.context.EconomyContext;
import gg.mylittleplanet.skyblock.gui.ConfigChestGUI;
import gg.mylittleplanet.skyblock.gui.GUIConfig;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import gg.mylittleplanet.skyblock.trade.PlayerTrade;
import gg.mylittleplanet.skyblock.trade.Trade;
import gg.mylittleplanet.skyblock.trade.TradeManager;
import gg.mylittleplanet.skyblock.trade.config.TradeConfig;
import gg.mylittleplanet.skyblock.trade.remote.RemoteItemStack;
import gg.mylittleplanet.toolkit.callback.SignCallback;
import gg.mylittleplanet.toolkit.task.TaskScheduler;
import gg.mylittleplanet.toolkit.task.Tasks;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

import java.util.*;
import java.util.stream.IntStream;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

public class PlayerTradeGUI extends ConfigChestGUI {
    private final TaskScheduler taskScheduler = INSTANCE.getTaskScheduler();
    private final TradeManager tradeManager = INSTANCE.getTradeManager();
    private final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();

    private final PlayerTradeConfigGUI tradeConfig;

    private final OutlinePane sourcePane;
    private final OutlinePane targetPane;

    private final StaticPane optionsPane;
    private final int maxItems;

    private final @NotNull Player player;
    private final @NotNull Trade trade;
    private final @NotNull PlayerTrade localTradeInstance;
    private final @NotNull PlayerTrade remoteTradeInstance;

    public PlayerTradeGUI(@NotNull Player player, @NotNull PlayerTrade localTradeInstance) {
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
        this.setOnClose(event -> {
            if (Bukkit.isStopping() || this.trade.isCompleted()) return;

            if (this.localTradeInstance.isAccepted()) {
                this.taskScheduler.schedule(Tasks.sync(INSTANCE, ctx -> this.show(player)));
                return;
            }

            this.cancelTrade();
        });

        this.redraw();
        this.resetCountdown();

        this.addPane(Slot.fromIndex(0), this.patternPane);
        this.addPane(Slot.fromIndex(0), this.sourcePane);
        this.addPane(Slot.fromIndex(0), this.targetPane);
        this.addPane(Slot.fromIndex(0), this.optionsPane);

        this.setOnBottomClick(event -> {
            final ItemStack itemStack = event.getCurrentItem();
            if (itemStack == null) return;

            if (this.localTradeInstance.isAccepted() || this.localTradeInstance.getItems().size() >= this.maxItems) return;

            final RemoteItemStack clone = new RemoteItemStack(UUID.randomUUID(), itemStack.clone());
            this.tradeManager.addLocalItem(this.trade, player.getUniqueId(), clone);

            itemStack.setAmount(0);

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
                event -> {
                    this.localTradeInstance.toggleAccepted();
                    this.tradeManager.communicateTradeAccepted(this.localTradeInstance);
                    this.redraw();
                });

        this.setButton(
                this.optionsPane,
                this.remoteTradeInstance.isAccepted() ? "remote_accepted" : "remote_waiting",
                new TagResolver[0],
                event -> {}
        );

        for (@NotNull RemoteItemStack itemStack : new ArrayList<>(this.localTradeInstance.getItems()))
            this.sourcePane.addItem(this.getLocalItem(itemStack));

        for (@NotNull RemoteItemStack itemStack : new ArrayList<>(this.remoteTradeInstance.getItems()))
            this.targetPane.addItem(this.getRemoteItem(itemStack));

        this.setButton(
                this.optionsPane,
                "local_money",
                new TagResolver[]{
                        Placeholder.parsed("money", this.localTradeInstance.getMoneyOffer() + "")
                },
                event -> {
                    if (this.localTradeInstance.isAccepted()) return;

                    final List<String> lines = TradeConfig.MONEY_OFFER_SIGN_LINES.get();
                    final int index = IntStream.range(0, 4)
                            .filter(i -> lines.get(i).isEmpty())
                            .findFirst()
                            .orElse(0);

                    this.taskScheduler.schedule(Tasks.sync(INSTANCE, ctx -> {
                        this.player.closeInventory();
                        new SignCallback<>(SignCallback.Parser.FORMATTED_LONG, this.player)
                                .onSuccess(moneyAmount ->
                                        this.taskScheduler.schedule(Tasks.sync(INSTANCE, ctx2 -> {
                                            final long local = this.localTradeInstance.getMoneyOffer();
                                            if (local != 0)
                                                MLPEconomyType.MONEY.deposit(player.getUniqueId(), new EconomyContext(EconomyAction.PLAYER_TRADE), local);

                                            final long balance = MLPEconomyType.MONEY.getBalance(this.player.getUniqueId());
                                            if (moneyAmount > balance) {
                                                this.player.sendMessage(ColorUtils.color(MLPMessages.TRADE_NOT_ENOUGH_MONEY.get()));

                                                this.redraw();
                                                this.show(this.player);

                                                return;
                                            }

                                            this.tradeManager.changeMoneyOffer(this.trade, this.player.getUniqueId(), moneyAmount);
                                            MLPEconomyType.MONEY.withdraw(player.getUniqueId(), new EconomyContext(EconomyAction.PLAYER_TRADE), moneyAmount);

                                            this.redraw();
                                            this.show(this.player);
                                        }))
                                )
                                .withReadIndex(index)
                                .withSignLines(lines)
                                .onTimeout(this::cancelTrade)
                                .onCancel(this::cancelTrade)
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
                event -> {
                }
        );

        this.update();
    }

    private void cancelTrade() {
        this.taskScheduler.schedule(Tasks.sync(INSTANCE, ctx -> {
            if (this.trade.isCompleted()) return;

            this.player.sendMessage(ColorUtils.color(
                    MLPMessages.TRADE_CANCELLED.get(),
                    Placeholder.parsed("player", this.player.getName())
            ));
            this.tradeManager.cancelTrade(this.trade, this.player.getUniqueId());

            this.tradeManager.givePlayerItems(player, this.localTradeInstance.getItems(), this.localTradeInstance.getMoneyOffer(), false);
        }));
    }

    public void resetCountdown() {
        this.setCountdown(5);
    }

    public void setCountdown(int countdown) {
        INSTANCE.getSounds().get("trade-gui-tick").play(this.player);
        final GUIConfig.GUIButton button = this.items.get("countdown");

        final GuiButton guiItem = new GuiButton(button.itemBuilder().clone()
                .setTagResolvers(
                        Placeholder.parsed("time", countdown + "")
                )
                .builder()
                .amount(countdown)
                .hideFlags()
                .build()
        );

        for (int slot : button.slots())
            this.optionsPane.addItem(guiItem, Slot.fromIndex(slot));

        this.update();
    }

    private @NotNull GuiItem getLocalItem(@NotNull RemoteItemStack itemStack) {
        return new GuiItem(itemStack.itemStack(), event -> {
            if (this.localTradeInstance.isAccepted()) return;

            this.tradeManager.removeLocalItem(this.trade, this.player.getUniqueId(), itemStack);

            final Collection<ItemStack> unAdded = this.player.getInventory().addItem(itemStack.itemStack()).values();
            if (!unAdded.isEmpty()) {
                final MLPPlayer mlpPlayer = this.playerManager.getFromCache(this.player.getUniqueId());
                mlpPlayer.addLostItems(unAdded);
            }

            this.redraw();
        });
    }

    private @NotNull GuiItem getRemoteItem(@NotNull RemoteItemStack itemStack) {
        return new GuiItem(itemStack.itemStack());
    }

}
