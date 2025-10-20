package gg.mylittleplanet.skyblock.trade.gui;

import gg.mylittleplanet.IF.gui.GuiItem;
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
import gg.mylittleplanet.skyblock.trade.TradeManager;
import gg.mylittleplanet.skyblock.trade.config.TradeConfig;
import gg.mylittleplanet.skyblock.trade.remote.RemoteItemStack;
import gg.mylittleplanet.toolkit.callback.SignCallback;
import gg.mylittleplanet.toolkit.task.TaskScheduler;
import gg.mylittleplanet.toolkit.task.Tasks;
import lombok.Setter;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

import java.util.*;
import java.util.stream.IntStream;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

public class PlayerTradeGUI extends ConfigChestGUI {

    private final TaskScheduler taskScheduler = INSTANCE.getTaskScheduler();

    private final PlayerTradeConfigGUI tradeConfig;
    private final TradeManager tradeManager = INSTANCE.getTradeManager();
    private final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();

    private final OutlinePane sourcePane;
    private final OutlinePane targetPane;

    private final StaticPane optionsPane;
    private final int maxItems;

    private final @NotNull Player player;
    private final @NotNull PlayerTrade trade;
    @Setter
    private boolean cancelledRemotely = false;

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
            if (this.cancelledRemotely) return;

            this.cancelTrade();
        });

        this.redraw();
        this.resetCountdown();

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
                new TagResolver[]{
                        Placeholder.parsed("player", this.trade.getTargetInfo().playerName())
                },
                event -> {
                }
        );

        for (@NotNull RemoteItemStack itemStack : new ArrayList<>(this.trade.getItems()))
            this.sourcePane.addItem(this.getLocalItem(itemStack));

        for (@NotNull RemoteItemStack itemStack : new ArrayList<>(this.trade.getRemoteItems()))
            this.targetPane.addItem(this.getRemoteItem(itemStack));

        this.setButton(
                this.optionsPane,
                "local_money",
                new TagResolver[]{
                        Placeholder.parsed("money", this.trade.getLocalMoney() + "")
                },
                event -> {
                    if (this.trade.isLocalAccept()) return;

                    final List<String> lines = TradeConfig.MONEY_OFFER_SIGN_LINES.get();
                    final int index = IntStream.range(0, 4)
                            .filter(i -> lines.get(i).isEmpty())
                            .findFirst()
                            .orElse(0);

                    this.cancelledRemotely = true;
                    this.taskScheduler.schedule(Tasks.sync(INSTANCE, ctx -> {
                        this.player.closeInventory();
                        new SignCallback<>(SignCallback.Parser.FORMATTED_LONG, this.player)
                                .onSuccess(moneyAmount ->
                                        this.taskScheduler.schedule(Tasks.sync(INSTANCE, ctx2 -> {
                                            final long local = this.trade.getLocalMoney();
                                            if (local != 0)
                                                MLPEconomyType.MONEY.deposit(player.getUniqueId(), new EconomyContext(EconomyAction.PLAYER_TRADE), local);

                                            final long balance = MLPEconomyType.MONEY.getBalance(this.player.getUniqueId());
                                            if (moneyAmount > balance) {
                                                this.player.sendMessage(ColorUtils.color(MLPMessages.TRADE_NOT_ENOUGH_MONEY.get()));

                                                final PlayerTradeGUI gui = this.trade.getInventory();
                                                gui.setCancelledRemotely(false);
                                                this.redraw();
                                                gui.show(this.player);

                                                return;
                                            }

                                            this.trade.setLocalMoney(moneyAmount);
                                            this.tradeManager.changeMoneyOffer(this.trade, moneyAmount);

                                            MLPEconomyType.MONEY.withdraw(player.getUniqueId(), new EconomyContext(EconomyAction.PLAYER_TRADE), moneyAmount);

                                            final PlayerTradeGUI gui = this.trade.getInventory();
                                            gui.setCancelledRemotely(false);
                                            this.redraw();
                                            gui.show(this.player);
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
                        Placeholder.parsed("money", this.trade.getRemoteMoney() + ""),
                        Placeholder.parsed("player", this.trade.getTargetInfo().playerName())
                },
                event -> {
                }
        );

        this.update();
    }

    private void cancelTrade() {
        this.taskScheduler.schedule(Tasks.sync(INSTANCE, ctx -> {
            this.player.sendMessage(ColorUtils.color(MLPMessages.TRADE_CANCELLED.get()));
            this.tradeManager.cancelTrade(this.trade);

            this.tradeManager.givePlayerItems(player, trade.getItems(), this.trade.getLocalMoney(), false);
        }));
    }

    public void resetCountdown() {
        this.setCountdown(5);
    }

    public void setCountdown(int countdown) {
        INSTANCE.getSounds().get("trade-gui-tick").play(this.player);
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

    public void modifyRemoteMoneyOffer(long moneyOffer) {
        this.trade.setRemoteMoney(moneyOffer);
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
                mlpPlayer.addLostItems(unAdded);
            }

            this.redraw();
        });
    }

    private @NotNull GuiItem getRemoteItem(@NotNull RemoteItemStack itemStack) {
        return new GuiItem(itemStack.itemStack());
    }

}
