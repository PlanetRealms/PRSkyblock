package com.planetrealms.skyblock.planet.points.gui;

import com.planetrealms.IF.pane.StaticPane;
import com.planetrealms.IF.pane.util.Slot;
import com.planetrealms.commons.utils.ColorUtils;
import com.planetrealms.commons.utils.TimeUtils;
import com.planetrealms.protocol.logging.DebugSourceImpl;
import com.planetrealms.protocol.sound.PRSounds;
import com.planetrealms.skyblock.config.PRMessages;
import com.planetrealms.skyblock.economy.PREconomyType;
import com.planetrealms.skyblock.economy.context.EconomyAction;
import com.planetrealms.skyblock.economy.context.EconomyContext;
import com.planetrealms.skyblock.gui.ConfigChestGUI;
import com.planetrealms.skyblock.planet.data.PlanetData;
import com.planetrealms.skyblock.planet.data.PlanetDataManager;
import com.planetrealms.skyblock.planet.points.PlanetPoints;
import com.planetrealms.skyblock.planet.points.config.PlanetPointPurchaseConfig;
import com.planetrealms.skyblock.planet.points.source.PlanetPointsSource;
import com.planetrealms.skyblock.planet.points.source.PlanetPointsSourceType;
import com.planetrealms.skyblock.planet.remote.RemotePlanetData;
import com.planetrealms.skyblock.planet.remote.RemotePlanetManager;
import com.planetrealms.skyblock.planet.remote.communication.player.points.PlanetPlayerPurchasePointRequest;
import com.planetrealms.skyblock.player.PRPlayerManager;
import com.planetrealms.skyblock.player.deferred_messages.PlayerDeferredMessagesManager;
import com.planetrealms.skyblock.server.remote.BackendRequestExecutor;
import com.planetrealms.toolkit.callback.ChatCallback;
import com.planetrealms.toolkit.task.TaskScheduler;
import com.planetrealms.toolkit.task.Tasks;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

import static com.planetrealms.skyblock.PRSkyblock.DEBUG_LOGGER;
import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;
import static com.planetrealms.skyblock.planet.PlanetUtils.notifyAllOnlineMembers;

public class PlanetPointsGUI extends ConfigChestGUI {
    private final BackendRequestExecutor requestExecutor = INSTANCE.getBackendRequestExecutor();
    private static final PRPlayerManager PLAYER_MANAGER = INSTANCE.getPlayerManager();
    private static final PlayerDeferredMessagesManager DEFERRED_MESSAGES_MANAGER = INSTANCE.getPlayerDeferredMessagesManager();
    private final RemotePlanetManager remotePlanetManager = INSTANCE.getRemotePlanetManager();
    private final PlanetDataManager planetDataManager = INSTANCE.getPlanetDataManager();
    private static final PRSounds SOUNDS = INSTANCE.getSounds();
    private final TaskScheduler taskScheduler = INSTANCE.getTaskScheduler();

    private final StaticPane pane;
    private final @NotNull UUID planetId;

    public PlanetPointsGUI(@NotNull UUID planetId) {
        super("planet_points");
        this.planetId = planetId;
        this.pane = new StaticPane(9, this.getRows());

        final RemotePlanetData data = this.getPlanetData();
        final PlanetPoints points = data.getPoints();
        final PlanetPointPurchaseConfig purchaseConfig = data.getPlanetConfig().pointPurchaseConfig();

        for (PlanetPointsSourceType sourceType : PlanetPointsSourceType.values()) {
            final PlanetPointsSource<?> source = points.getSource(sourceType);

            final String lowercase = sourceType.name().toLowerCase();
            this.addResolver(Placeholder.parsed(lowercase + "_points", (int) source.getTotalPoints() + ""));
        }

        this.addResolver(Placeholder.parsed("points", (int) points.getTotalPoints() + ""));
        this.addResolver(Placeholder.parsed("bonus", (int) points.getBonusPoints() + ""));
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
                event -> {
                }
        );

        final PlanetPointPurchaseConfig purchaseConfig = data.getPlanetConfig().pointPurchaseConfig();
        final long price = purchaseConfig.planetPointPrice();
        this.setButton(this.pane,
                "buy",
                new TagResolver[0],
                event -> {
                    final Player player = (Player) event.getWhoClicked();
                    final UUID playerId = player.getUniqueId();

                    this.taskScheduler.schedule(Tasks.sync(INSTANCE, ctx -> player.closeInventory()));
                    if (this.getPlanetData().getPurchasedPointsToday() >= purchaseConfig.maxPlanetPoints()) {
                        player.sendMessage(ColorUtils.color(PRMessages.MAX_POINTS_PURCHASE_REACHED.get(), this.getResolvers().toArray(new TagResolver[0])));
                        return;
                    }

                    player.sendMessage(ColorUtils.color(PRMessages.TYPE_AMOUNT_POINTS_PURCHASE.get()));
                    new ChatCallback<>(ChatCallback.Parser.FORMATTED_LONG, player)
                            .onCondition(amount -> {
                                if (amount <= 0) {
                                    player.sendMessage(ColorUtils.color(PRMessages.POSITIVE_NUMBER.get()));
                                    this.SOUNDS.get("positive-number").play(player);
                                    return false;
                                }

                                return true;
                            })
                            .onFail(amountStr -> {
                                player.sendMessage(ColorUtils.color(
                                        PRMessages.NOT_VALID_NUMBER.get(),
                                        Placeholder.parsed("input", amountStr)
                                ));
                                SOUNDS.get("not-valid-number").play(player);
                            })
                            .onCancel(() -> {
                                player.sendMessage(ColorUtils.color(PRMessages.POINT_PURCHASE_CANCELLED.get()));
                                this.SOUNDS.get("planet-points-purchase-cancelled").play(player);
                            })
                            .onSuccess(pointsToPurchase ->
                                    this.taskScheduler.schedule(Tasks.sync(INSTANCE, ctx2 -> {
                                        final RemotePlanetData updatedData = this.getPlanetData();
                                        final long remainingPoints = updatedData.getPlanetConfig().pointPurchaseConfig().maxPlanetPoints() - updatedData.getPurchasedPointsToday();
                                        if (pointsToPurchase > remainingPoints) {
                                            player.sendMessage(ColorUtils.color(
                                                    PRMessages.TOO_MANY_POINTS_TO_PURCHASE.get(),
                                                    Placeholder.parsed("points", remainingPoints + "")
                                            ));
                                            return;
                                        }

                                        final PREconomyType economyType = PREconomyType.MONEY;
                                        final long finalPrice;
                                        final int finalAmount;
                                        try {
                                            finalPrice = Math.multiplyExact(price, pointsToPurchase);
                                            finalAmount = Math.toIntExact(pointsToPurchase);
                                            if (finalPrice <= 0) {
                                                throw new ArithmeticException("Invalid purchase price");
                                            }
                                        } catch (ArithmeticException exception) {
                                            player.sendMessage(ColorUtils.color(PRMessages.NOT_VALID_NUMBER.get()));
                                            return;
                                        }

                                        if (economyType.getBalance(playerId) < finalPrice) {
                                            player.sendMessage(ColorUtils.color(PRMessages.POINTS_NOT_ENOUGH_MONEY.get()));
                                            return;
                                        }

                                        final EconomyContext context = new EconomyContext(EconomyAction.POINTS_PURCHASE);
                                        final String targetServer = this.remotePlanetManager.getServerByPlanetId(planetId);

                                        economyType.withdraw(playerId, context, finalPrice)
                                                .handle((debited, error) -> {
                                                    if (error != null) {
                                                        DEBUG_LOGGER.error(
                                                                DebugSourceImpl.PLANET_POINTS,
                                                                "Unable to charge " + playerId + " for planet points",
                                                                error
                                                        );
                                                    }
                                                    return error == null && Boolean.TRUE.equals(debited);
                                                })
                                                .thenCompose(debited -> {
                                                    if (!debited) {
                                                        return CompletableFuture.completedFuture(false);
                                                    }
                                                    return this.applyPointPurchase(
                                                                    planetId,
                                                                    playerId,
                                                                    finalAmount,
                                                                    targetServer
                                                            )
                                                            .handle((applied, error) -> {
                                                                if (error != null) {
                                                                    DEBUG_LOGGER.error(
                                                                            DebugSourceImpl.PLANET_POINTS,
                                                                            "Unable to apply planet points purchase on " + planetId,
                                                                            error
                                                                    );
                                                                }
                                                                if (error == null && Boolean.TRUE.equals(applied)) {
                                                                    return CompletableFuture.completedFuture(true);
                                                                }

                                                                return this.taskScheduler.supplySync(INSTANCE, () ->
                                                                        economyType.deposit(
                                                                                playerId,
                                                                                context,
                                                                                finalPrice
                                                                        )
                                                                )
                                                                .thenCompose(refund -> refund)
                                                                .handle((refunded, refundError) -> {
                                                                            if (refundError != null) {
                                                                                DEBUG_LOGGER.error(
                                                                                        DebugSourceImpl.PLANET_POINTS,
                                                                                        "Unable to refund " + playerId + " after failed points purchase",
                                                                                        refundError
                                                                                );
                                                                            } else if (!Boolean.TRUE.equals(refunded)) {
                                                                                DEBUG_LOGGER.error(
                                                                                        DebugSourceImpl.PLANET_POINTS,
                                                                                        "Refund rejected for " + playerId + " after failed points purchase"
                                                                                );
                                                                            }
                                                                            return false;
                                                                        });
                                                            })
                                                            .thenCompose(refundOrSuccess -> refundOrSuccess);
                                                })
                                                .whenComplete((success, error) ->
                                                        this.taskScheduler.schedule(Tasks.sync(INSTANCE, _ -> {
                                                            if (error != null) {
                                                                DEBUG_LOGGER.error(
                                                                        DebugSourceImpl.PLANET_POINTS,
                                                                        "Points purchase failed for " + playerId,
                                                                        error
                                                                );
                                                            }

                                                            if (error == null && Boolean.TRUE.equals(success)) {
                                                                player.sendMessage(ColorUtils.color(
                                                                        PRMessages.BONUS_POINTS_PURCHASED.get(),
                                                                        Placeholder.parsed("points", String.valueOf(finalAmount))
                                                                ));
                                                            } else {
                                                                player.sendMessage(ColorUtils.color(
                                                                        PRMessages.POINT_PURCHASE_CANCELLED.get()
                                                                ));
                                                            }
                                                        }))
                                                );
                                    }))
                            )
                            .display();
                });

        this.addPane(Slot.fromIndex(0), this.pane);
    }

    private CompletableFuture<Boolean> applyPointPurchase(
            @NotNull UUID planetId,
            @NotNull UUID playerId,
            int amount,
            String targetServer
    ) {
        if (targetServer != null && !targetServer.equals(INSTANCE.getServerId())) {
            return this.requestExecutor.forwardBoolean(
                    targetServer,
                    new PlanetPlayerPurchasePointRequest(planetId, playerId, amount),
                    DebugSourceImpl.PLANET_POINTS,
                    "purchase of " + amount + " points for planet " + planetId
            );
        }

        return this.taskScheduler.supplySync(INSTANCE, () -> {
            final PlanetData data = this.planetDataManager.getFromCache(planetId);
            if (data == null) {
                DEBUG_LOGGER.error(
                        DebugSourceImpl.PLANET_POINTS,
                        "Cannot purchase points for unloaded planet " + planetId
                );
                return false;
            }

            final long remaining = data.getPlanetConfig().pointPurchaseConfig().maxPlanetPoints()
                    - data.getPurchasedPointsToday();
            if (amount > remaining) {
                return false;
            }

            handlePurchasePoints(data, playerId, amount);
            return true;
        });
    }

    public static void handlePurchasePoints(@NotNull PlanetData planetData, @NotNull UUID senderId, int finalAmount) {
        final UUID planetId = planetData.getPlanetId();

        planetData.purchasePoint(finalAmount);

        notifyMembersAboutBonusPointsPurchase(
                planetId,
                planetData.getMembersUUIDs(true),
                senderId,
                finalAmount,
                planetData.getPlanetConfig().pointPurchaseConfig().maxPlanetPoints() - planetData.getPurchasedPointsToday()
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
                PRMessages.BONUS_POINTS_PURCHASE_NOTIFY.get(),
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

        DEFERRED_MESSAGES_MANAGER.addDeferredMessageToOfflineMembers(
                planetId,
                members,
                msg,
                sound,
                null,
                "planet_bonus_points_purchase",
                Map.of(
                        "amount", String.valueOf(amount)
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
