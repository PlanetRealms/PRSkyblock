package gg.mylittleplanet.skyblock.trade.gui;

import gg.mylittleplanet.IF.adventuresupport.ComponentHolder;
import gg.mylittleplanet.IF.gui.GuiItem;
import gg.mylittleplanet.IF.gui.type.ChestGui;
import gg.mylittleplanet.IF.pane.OutlinePane;
import gg.mylittleplanet.IF.pane.Pane;
import gg.mylittleplanet.IF.pane.PatternPane;
import gg.mylittleplanet.IF.pane.StaticPane;
import gg.mylittleplanet.IF.pane.util.Pattern;
import gg.mylittleplanet.skyblock.config.MLPMessages;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import gg.mylittleplanet.skyblock.trade.PlayerTrade;
import gg.mylittleplanet.skyblock.trade.TradeManager;
import gg.mylittleplanet.skyblock.trade.config.TradeConfig;
import gg.mylittleplanet.skyblock.trade.remote.RemoteItemStack;
import gg.mylittleplanet.toolkit.builder.ConfigItemBuilder;
import gg.mylittleplanet.toolkit.builder.ItemBuilder;
import gg.mylittleplanet.toolkit.task.TaskScheduler;
import gg.mylittleplanet.toolkit.task.Tasks;
import gg.mylittleplanet.toolkit.utils.ColorUtils;
import lombok.Setter;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.Collection;
import java.util.UUID;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

// FIXME make configurable
public class PlayerTradeGUI extends ChestGui {

    private static final int MAX_ITEMS = 20;

    private final TaskScheduler taskScheduler = INSTANCE.getTaskScheduler();
    private final TradeManager tradeManager = INSTANCE.getTradeManager();
    private final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();
    private final OutlinePane sourcePane = new OutlinePane(0, 1, 4, 5);
    private final OutlinePane targetPane = new OutlinePane(5, 1, 4, 5);

    private final Pattern pattern = new Pattern(
            "222203333",
            "000010000",
            "000010000",
            "000010000",
            "000010000",
            "000000000"
    );
    private final PatternPane patternPane = new PatternPane(0, 0, 9, 6, Pane.Priority.HIGH, this.pattern);
    private final StaticPane optionsPane = new StaticPane(4, 0, 1, 6, Pane.Priority.HIGH);

    private final @NotNull Player player;
    private final @NotNull PlayerTrade trade;
    @Setter
    private boolean closeable = false;

    public PlayerTradeGUI(@NotNull Player player, @NotNull PlayerTrade trade) {
        super(
                6,
                ComponentHolder.of(ColorUtils.color(
                        player.getName() + " | " + trade.getTargetInfo().playerName()
                ))
        );
        this.player = player;
        this.trade = trade;
        this.initialize();
    }

    private void initialize() {
        this.setOnGlobalClick(event -> event.setCancelled(true));
        this.setOnClose(event -> {
            if (!this.tradeManager.has(this.player.getUniqueId()) || this.closeable) return;
            if (Bukkit.isStopping()) return;
            this.taskScheduler.schedule(Tasks.sync(INSTANCE, ctx ->
                    this.trade.getInventory().show(this.player)
            ));
        });

        this.redraw();
        this.resetCountdown();
        this.optionsPane.addItem(new GuiItem(TradeConfig.CANCEL_ITEM.get().build(), event -> {
            this.player.sendMessage(ColorUtils.color(MLPMessages.TRADE_CANCELLED.get()));
            this.tradeManager.cancelTrade(trade);

            this.tradeManager.givePlayerItems(player, trade.getItems());

            this.taskScheduler.schedule(Tasks.sync(INSTANCE, ctx ->
                    player.closeInventory(InventoryCloseEvent.Reason.PLUGIN)
            ));
        }), 0, 5);

        this.addPane(this.patternPane);
        this.addPane(this.sourcePane);
        this.addPane(this.targetPane);
        this.addPane(this.optionsPane);

        this.setOnBottomClick(event -> {
            final ItemStack itemStack = event.getCurrentItem();
            if (itemStack == null) return;
            if (this.trade.getItems().size() >= MAX_ITEMS) return;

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
        this.patternPane.clear();

        this.patternPane.bindItem('1', new GuiItem(new ItemBuilder(Material.BLACK_STAINED_GLASS_PANE).displayName(Component.empty()).build()));
        this.patternPane.bindItem('2', this.getLocalAcceptButton());
        this.patternPane.bindItem('3', this.getRemoteAcceptButton());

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
        this.optionsPane.addItem(new GuiItem(TradeConfig.COUNTDOWN_ITEM.get().clone()
                .setTagResolvers(Placeholder.parsed("time", countdown + ""))
                .builder()
                .amount(countdown)
                .build()
        ), 0, 0);
        this.update();
    }

    private @NotNull GuiItem getLocalAcceptButton() {
        final ItemStack itemStack = this.trade.isLocalAccept()
                ? TradeConfig.LOCAL_ACCEPTED.get().build()
                : TradeConfig.LOCAL_WAITING.get().build();

        return new GuiItem(itemStack, event -> {
            this.trade.toggleLocalAccept();
            this.tradeManager.setAccepted(this.trade);
            this.redraw();
        });
    }

    private @NotNull GuiItem getRemoteAcceptButton() {
        final ConfigItemBuilder builder = this.trade.isRemoteAccept()
                ? TradeConfig.REMOTE_ACCEPTED.get()
                : TradeConfig.REMOTE_WAITING.get();
        builder.setTagResolvers(Placeholder.parsed("player", this.trade.getTargetInfo().playerName()));

        return new GuiItem(builder.build());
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
