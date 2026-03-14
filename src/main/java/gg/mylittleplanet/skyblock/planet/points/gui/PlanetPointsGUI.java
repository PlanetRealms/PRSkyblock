package gg.mylittleplanet.skyblock.planet.points.gui;

import gg.mylittleplanet.IF.pane.StaticPane;
import gg.mylittleplanet.IF.pane.util.Slot;
import gg.mylittleplanet.commons.utils.ColorUtils;
import gg.mylittleplanet.commons.utils.TimeUtils;
import gg.mylittleplanet.protocol.sound.MLPSounds;
import gg.mylittleplanet.skyblock.config.MLPMessages;
import gg.mylittleplanet.skyblock.economy.MLPEconomyType;
import gg.mylittleplanet.skyblock.economy.context.EconomyAction;
import gg.mylittleplanet.skyblock.economy.context.EconomyContext;
import gg.mylittleplanet.skyblock.gui.ConfigChestGUI;
import gg.mylittleplanet.skyblock.planet.data.PlanetData;
import gg.mylittleplanet.skyblock.planet.data.PlanetDataManager;
import gg.mylittleplanet.skyblock.planet.points.PlanetPoints;
import gg.mylittleplanet.skyblock.planet.points.config.PlanetPointPurchaseConfig;
import gg.mylittleplanet.skyblock.planet.points.source.PlanetPointsSource;
import gg.mylittleplanet.skyblock.planet.points.source.PlanetPointsSourceType;
import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetData;
import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetManager;
import gg.mylittleplanet.skyblock.planet.remote.event.player.points.RemotePlanetPlayerPurchasePointEvent;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import gg.mylittleplanet.toolkit.callback.ChatCallback;
import gg.mylittleplanet.toolkit.message_queue.RemoteEventBus;
import gg.mylittleplanet.toolkit.task.TaskScheduler;
import gg.mylittleplanet.toolkit.task.Tasks;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.Map;
import java.util.Set;
import java.util.UUID;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;
import static gg.mylittleplanet.skyblock.planet.PlanetUtils.addDeferredMessageToOfflineMembers;
import static gg.mylittleplanet.skyblock.planet.PlanetUtils.notifyAllOnlineMembers;

public class PlanetPointsGUI extends ConfigChestGUI {
    private static final MLPPlayerManager PLAYER_MANAGER = INSTANCE.getPlayerManager();
    private final RemotePlanetManager remotePlanetManager = INSTANCE.getRemotePlanetManager();
    private final PlanetDataManager planetDataManager = INSTANCE.getPlanetDataManager();
    private static final MLPSounds SOUNDS = INSTANCE.getSounds();
    private final TaskScheduler taskScheduler = INSTANCE.getTaskScheduler();

    private final StaticPane pane;
    private final @NotNull UUID planetId;

    public PlanetPointsGUI(@NotNull UUID planetId) {
        super("planet_points");
        this.planetId = planetId;
        this.pane = new StaticPane(9, this.getRows());

        final RemotePlanetData data = this.getPlanetData();
        final PlanetPoints points = data.getPoints();
        final PlanetPointPurchaseConfig purchaseConfig = data.getPlanetConfig().pointPurchases();

        for (PlanetPointsSourceType sourceType : PlanetPointsSourceType.values()) {
            final PlanetPointsSource<?> source = points.getSource(sourceType);

            final String lowercase = sourceType.name().toLowerCase();
            this.addResolver(Placeholder.parsed(lowercase + "_points", (int)source.getTotalPoints() + ""));
        }

        this.addResolver(Placeholder.parsed("points", (int)points.getTotalPoints() + ""));
        this.addResolver(Placeholder.parsed("bonus", (int)points.getBonusPoints() + ""));
        this.addResolver(Placeholder.parsed("points_bought_today", data.getPurchasedPointsToday() + ""));
        this.addResolver(Placeholder.parsed("max_points_day", purchaseConfig.maxPlanetPoints() + ""));
        this.addResolver(Placeholder.parsed("remaining_bonus", String.valueOf(purchaseConfig.maxPlanetPoints() - data.getPurchasedPointsToday())));
        this.addResolver(Placeholder.parsed("reset_time", TimeUtils.formatTime(Math.max(0, data.getPurchasePointTimestamp() - System.currentTimeMillis()) / 1000L)));
        this.addResolver(Placeholder.parsed("price", purchaseConfig.planetPointPrice() + ""));

        this.initialize();
        this.runUpdateTask();
    }

    @Override
    protected void fill() {
        final RemotePlanetData data = this.getPlanetData();

        this.setButton(this.pane,
                "points",
                new TagResolver[0],
                event -> {}
        );

        final PlanetPointPurchaseConfig purchaseConfig = data.getPlanetConfig().pointPurchases();
        final long price = purchaseConfig.planetPointPrice();
        this.setButton(this.pane,
                "buy",
                new TagResolver[0],
                event -> {
                    final Player player = (Player) event.getWhoClicked();
                    final UUID playerId = player.getUniqueId();

                    this.taskScheduler.schedule(Tasks.sync(INSTANCE, ctx -> player.closeInventory()));
                    if (this.getPlanetData().getPurchasedPointsToday() >= purchaseConfig.maxPlanetPoints()) {
                        player.sendMessage(ColorUtils.color(MLPMessages.MAX_POINTS_PURCHASE_REACHED.get(), this.getResolvers().toArray(new TagResolver[0])));
                        return;
                    }

                    player.sendMessage(ColorUtils.color(MLPMessages.TYPE_AMOUNT_POINTS_PURCHASE.get()));
                    new ChatCallback<>(ChatCallback.Parser.FORMATTED_LONG, player)
                            .onCondition(amount -> {
                                if (amount <= 0) {
                                    player.sendMessage(ColorUtils.color(MLPMessages.POSITIVE_NUMBER.get()));
                                    this.SOUNDS.get("positive-number").play(player);
                                    return false;
                                }

                                return true;
                            })
                            .onFail(amountStr -> {
                                player.sendMessage(ColorUtils.color(
                                        MLPMessages.NOT_VALID_NUMBER.get(),
                                        Placeholder.parsed("input", amountStr)
                                ));
                                SOUNDS.get("not-valid-number").play(player);
                            })
                            .onCancel(() -> {
                                player.sendMessage(ColorUtils.color(MLPMessages.POINT_PURCHASE_CANCELLED.get()));
                                this.SOUNDS.get("planet-points-purchase-cancelled").play(player);
                            })
                            .onSuccess(pointsToPurchase ->
                                    this.taskScheduler.schedule(Tasks.sync(INSTANCE, ctx2 -> {
                                        final RemotePlanetData updatedData = this.getPlanetData();
                                        final long remainingPoints = updatedData.getPlanetConfig().pointPurchases().maxPlanetPoints() - updatedData.getPurchasedPointsToday();
                                        if (pointsToPurchase > remainingPoints) {
                                            player.sendMessage(ColorUtils.color(
                                                    MLPMessages.TOO_MANY_POINTS_TO_PURCHASE.get(),
                                                    Placeholder.parsed("points", remainingPoints + "")
                                            ));
                                            return;
                                        }

                                        final MLPEconomyType economyType = MLPEconomyType.MONEY;
                                        final long finalPrice = price * pointsToPurchase;
                                        if (economyType.getBalance(playerId) < finalPrice) {
                                            player.sendMessage(ColorUtils.color(MLPMessages.POINTS_NOT_ENOUGH_MONEY.get()));
                                            return;
                                        }

                                        final EconomyContext context = new EconomyContext(EconomyAction.POINTS_PURCHASE);
                                        economyType.withdraw(playerId, context, finalPrice);

                                        String targetServer = this.remotePlanetManager.getServerByPlanetId(planetId);
                                        if (targetServer == null)
                                            targetServer = INSTANCE.getServerId();

                                        final int finalAmount = Math.toIntExact(pointsToPurchase);

                                        // planet is loaded here, so we also call the local bus
                                        if (targetServer.equals(INSTANCE.getServerId())) {
                                            final PlanetData planetData = this.planetDataManager.getFromCache(planetId);
                                            handlePurchasePoints(planetData, playerId, finalAmount);
                                        }

                                        final RemotePlanetPlayerPurchasePointEvent remoteEvent = new RemotePlanetPlayerPurchasePointEvent(
                                                this.planetId,
                                                playerId,
                                                finalAmount
                                        );

                                        final RemoteEventBus eventBus = INSTANCE.getRemoteEventBus();
                                        eventBus.postToServer(remoteEvent, targetServer);

                                        player.sendMessage(ColorUtils.color(
                                                MLPMessages.BONUS_POINTS_PURCHASED.get(),
                                                Placeholder.parsed("points", finalAmount + "")
                                        ));
                                    }))
                            )
                            .display();
                });

        this.addPane(Slot.fromIndex(0), this.pane);
    }

    public static void handlePurchasePoints(@NotNull PlanetData planetData, @NotNull UUID senderId, int finalAmount) {
        final UUID planetId = planetData.getPlanetId();

        planetData.purchasePoint(finalAmount);

        notifyMembersAboutBonusPointsPurchase(
                planetId,
                planetData.getMembersUUIDs(true),
                senderId,
                finalAmount,
                planetData.getPlanetConfig().pointPurchases().maxPlanetPoints() - planetData.getPurchasedPointsToday()
        );
    }

    private static void notifyMembersAboutBonusPointsPurchase(
            @NotNull UUID planetId,
            @NotNull Set<@NotNull UUID> members,
            @NotNull UUID playerId,
            long amount,
            long bonusPoints
    ) {
        final String playerName = PLAYER_MANAGER.getPlayerNameByIdSafe(playerId);

        final Component msg = ColorUtils.color(
                MLPMessages.BONUS_POINTS_PURCHASE_NOTIFY.get(),
                Placeholder.parsed("player", playerName),
                Placeholder.parsed("amount", String.valueOf(amount)),
                Placeholder.parsed("points_left", String.valueOf(bonusPoints))
        );
        final String sound = "planet-bonus-points-purchase-notify";

        notifyAllOnlineMembers(
                members,
                playerId,
                msg,
                SOUNDS.get(sound)
        );

        addDeferredMessageToOfflineMembers(
                members,
                msg,
                sound,
                null,
                "planet_bonus_points_purchase",
                Map.of(
                        "amount", String.valueOf(amount),
                        "planetId", planetId.toString()
                )
        );
    }

    private void runUpdateTask() {
        this.taskScheduler.schedule(Tasks.timer(INSTANCE, 0L, 20L, ctx -> {
            if (this.getViewerCount() == 0) {
                ctx.cancel();
                return;
            }

            this.updateDefaults();
        }));
    }

    private RemotePlanetData getPlanetData() {
        return this.remotePlanetManager.getPlanetDataByPlanetId(this.planetId, false);
    }
}
