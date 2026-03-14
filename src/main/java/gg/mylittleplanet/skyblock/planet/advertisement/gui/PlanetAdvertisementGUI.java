package gg.mylittleplanet.skyblock.planet.advertisement.gui;

import gg.mylittleplanet.toolkit.gui.button.GuiButton;
import gg.mylittleplanet.IF.pane.OutlinePane;
import gg.mylittleplanet.IF.pane.StaticPane;
import gg.mylittleplanet.IF.pane.util.Slot;
import gg.mylittleplanet.commons.utils.ColorUtils;
import gg.mylittleplanet.commons.utils.TimeUtils;
import gg.mylittleplanet.protocol.sound.MLPSounds;
import gg.mylittleplanet.skyblock.config.MLPMessages;
import gg.mylittleplanet.skyblock.economy.MLPEconomyType;
import gg.mylittleplanet.skyblock.gui.ConfigChestGUI;
import gg.mylittleplanet.skyblock.gui.GUIConfig;
import gg.mylittleplanet.skyblock.planet.advertisement.PlanetAdvertisementEntry;
import gg.mylittleplanet.skyblock.planet.advertisement.PlanetAdvertisementManager;
import gg.mylittleplanet.skyblock.planet.advertisement.bid.PlanetAdvertisementBidManager;
import gg.mylittleplanet.skyblock.planet.advertisement.config.PlanetAdvertisementConfig;
import gg.mylittleplanet.skyblock.planet.cmd.sub.PlanetWarpCmdExecutor;
import gg.mylittleplanet.skyblock.planet.remote.event.advertisement.RemotePlanetAdvertisementBidEvent;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import gg.mylittleplanet.toolkit.callback.ChatCallback;
import gg.mylittleplanet.toolkit.task.TaskScheduler;
import gg.mylittleplanet.toolkit.task.Tasks;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import org.bukkit.entity.HumanEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.jetbrains.annotations.NotNull;

import java.text.NumberFormat;
import java.util.UUID;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

public class PlanetAdvertisementGUI extends ConfigChestGUI {
    private final TaskScheduler taskScheduler = INSTANCE.getTaskScheduler();
    private final MLPSounds sounds = INSTANCE.getSounds();
    private final PlanetAdvertisementBidManager bidManager = INSTANCE.getPlanetAdvertisementBidManager();
    private final PlanetAdvertisementManager advertisementManager = INSTANCE.getPlanetAdvertisementManager();
    private final NumberFormat format = INSTANCE.getCompactNumberFormat();
    private final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();

    private final @NotNull UUID planetId;

    private final @NotNull OutlinePane planetPane;
    private final @NotNull StaticPane staticPane;

    public PlanetAdvertisementGUI(@NotNull UUID planetId) {
        super("planet_advertisement");

        this.planetId = planetId;

        this.planetPane = new OutlinePane(9, this.getRows());
        this.planetPane.applyMask(this.mask);

        this.staticPane = new StaticPane(9, this.getRows());

        this.updateResolvers();
        this.initialize();
        this.runUpdateTask();
    }

    private void updateResolvers() {
        this.clearResolvers();

        final long topBid = this.bidManager.getTopBid();
        final long currentBid = this.bidManager.getCurrentBid(this.planetId);

        this.addResolver(Placeholder.parsed("current_bid", this.format.format(currentBid)));
        this.addResolver(Placeholder.parsed("top_bid", this.format.format(topBid)));
        this.addResolver(Placeholder.parsed("time", TimeUtils.formatTime(this.bidManager.getRemainingTime() / 1000L)));
    }

    private void runUpdateTask() {
        this.taskScheduler.schedule(Tasks.timerAsync(INSTANCE, 20L, 20L, ctx -> {
            if (this.getViewerCount() == 0) {
                ctx.cancel();
                return;
            }

            if (!this.bidManager.isActive()) {
                ctx.cancel();
                this.taskScheduler.schedule(Tasks.sync(INSTANCE, ctx2 -> this.getViewers().forEach(HumanEntity::closeInventory)));
                return;
            }

            this.taskScheduler.schedule(Tasks.sync(INSTANCE, ctx2 -> this.reload()));
        }));
    }

    @Override
    protected void fill() {
        final GUIConfig.GUIButton button = this.items.get("planet_entry");

        for (PlanetAdvertisementEntry entry : this.advertisementManager.getSet()) {
            final String planetName = entry.getPlanetName();
            this.planetPane.addItem(new GuiButton(
                    button.itemBuilder().clone()
                            .setTagResolvers(
                                    Placeholder.parsed("name", planetName),
                                    Placeholder.parsed("bid", this.format.format(entry.getBid()))
                            )
                            .build(),
                    event -> {
                        final Player player = (Player) event.getWhoClicked();
                        final MLPPlayer mlpPlayer = this.playerManager.getFromCache(player.getUniqueId());

                        this.taskScheduler.schedule(Tasks.sync(INSTANCE, ctx -> player.closeInventory()));
                        this.taskScheduler.schedule(Tasks.async(INSTANCE, ctx ->
                                PlanetWarpCmdExecutor.warpToPlanet(mlpPlayer, entry.getPlanetId(), planetName)
                        ));
                    }
            ));
        }

        this.setButton(
                this.staticPane,
                "bid",
                new TagResolver[0],
                event -> {
                    final Player player = (Player) event.getWhoClicked();
                    if (event.isLeftClick()) {
                        final long newBid = PlanetAdvertisementConfig.QUICK_BID_INCREMENT.get();
                        this.bid(player, newBid);
                        return;
                    }

                    if (event.isRightClick()) {
                        player.sendMessage(ColorUtils.color(
                                MLPMessages.ENTER_A_BID_INCREMENT.get(),
                                this.getResolvers().toArray(new TagResolver[0])
                        ));

                        this.taskScheduler.schedule(Tasks.sync(INSTANCE, ctx -> {
                            player.closeInventory(InventoryCloseEvent.Reason.PLUGIN);
                            // Handle chat callback
                            new ChatCallback<>(ChatCallback.Parser.FORMATTED_LONG, player)
                                    .onCondition(amount -> {
                                        if (amount <= 0) {
                                            player.sendMessage(ColorUtils.color(MLPMessages.POSITIVE_NUMBER.get()));
                                            this.sounds.get("positive-number").play(player);
                                            return false;
                                        }

                                        return true;
                                    })
                                    .onFail(amountStr -> {
                                        player.sendMessage(ColorUtils.color(
                                                MLPMessages.NOT_VALID_NUMBER.get(),
                                                Placeholder.parsed("input", amountStr)
                                        ));
                                        this.sounds.get("not-valid-number").play(player);
                                    })
                                    .onCancel(() -> {
                                        player.sendMessage(ColorUtils.color(MLPMessages.BID_CANCELLED.get()));
                                        this.sounds.get("planet-bid-cancelled").play(player);
                                    })
                                    .onSuccess(amount ->
                                            this.taskScheduler.schedule(Tasks.sync(INSTANCE, ctx2 -> {
                                                this.bid(player, amount);
                                                this.show(player);
                                            }))
                                    )
                                    .display();
                        }));
                    }
                }
        );

        this.addPane(Slot.fromIndex(0), this.planetPane);
        this.addPane(Slot.fromIndex(0), this.staticPane);
    }

    private void reload() {
        this.planetPane.clear();
        this.staticPane.clear();

        this.updateResolvers();
        this.updateTitle();

        this.taskScheduler.schedule(Tasks.later(INSTANCE, 2L, ctx -> this.updateDefaults()));
    }

    private void bid(Player player, long newBid) {
        if (!this.bidManager.isActive()) {
            player.sendMessage(ColorUtils.color(MLPMessages.BIDS_NOT_ACTIVE.get()));
            return;
        }

        final long playerBalance = MLPEconomyType.MONEY.getBalance(player.getUniqueId());
        if (newBid > playerBalance) {
            player.sendMessage(ColorUtils.color(
                    MLPMessages.NOT_ENOUGH_MONEY_TO_BID.get(),
                    Placeholder.parsed("player_balance", this.format.format(playerBalance))
            ));
            this.sounds.get("planet-bid-not-enough-money").play(player);
            return;
        }

        this.bidManager.placeBid(this.planetId, newBid);
        INSTANCE.getRemoteEventBus().post(new RemotePlanetAdvertisementBidEvent(this.planetId, newBid));
        this.reload();
    }
}
