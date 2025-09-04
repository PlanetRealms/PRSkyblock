package gg.mylittleplanet.skyblock.planet.points.gui;

import gg.mylittleplanet.IF.pane.StaticPane;
import gg.mylittleplanet.event.bus.EventBus;
import gg.mylittleplanet.skyblock.config.MLPMessages;
import gg.mylittleplanet.skyblock.config.MLPSounds;
import gg.mylittleplanet.skyblock.economy.MLPEconomyType;
import gg.mylittleplanet.skyblock.gui.ConfigChestInventory;
import gg.mylittleplanet.skyblock.message_queue.RemoteEvent;
import gg.mylittleplanet.skyblock.message_queue.RemoteEventBus;
import gg.mylittleplanet.skyblock.planet.data.PlanetData;
import gg.mylittleplanet.skyblock.planet.points.PlanetPoints;
import gg.mylittleplanet.skyblock.planet.points.config.PlanetPointPurchaseConfig;
import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetData;
import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetManager;
import gg.mylittleplanet.skyblock.planet.remote.event.player.points.RemotePlanetPlayerPurchasePointEvent;
import gg.mylittleplanet.toolkit.chat.ChatCallback;
import gg.mylittleplanet.toolkit.task.TaskScheduler;
import gg.mylittleplanet.toolkit.task.Tasks;
import gg.mylittleplanet.toolkit.utils.ColorUtils;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

public class PlanetPointsGUI extends ConfigChestInventory {

    private final RemotePlanetManager remotePlanetManager = INSTANCE.getRemotePlanetManager();
    private final MLPSounds sounds = INSTANCE.getSounds();
    private final TaskScheduler taskScheduler = INSTANCE.getTaskScheduler();

    private final StaticPane pane;
    private final @NotNull UUID planetId;
    public PlanetPointsGUI(@NotNull UUID planetId) {
        super("planet_points");
        this.planetId = planetId;
        this.pane = new StaticPane(0, 0, 9, this.getRows());
    }

    @Override
    protected void fill() {
        final RemotePlanetData data = this.getPlanetData();
        final PlanetPoints points = data.getPoints();

        this.setButton(this.pane,
                "points",
                new TagResolver[] {
                        Placeholder.parsed("points", points.getTotalPoints() + ""),
                        Placeholder.parsed("bonus", points.getBonusPoints() + "")
                },
                event -> {}
        );

        final PlanetPointPurchaseConfig purchaseConfig = data.getPlanetConfig().pointPurchases();
        final long price = purchaseConfig.planetPointPrice();
        this.setButton(this.pane,
                "buy",
                new TagResolver[] {
                        Placeholder.parsed("price", price + "")
                },
                event -> {
                    final Player player = (Player) event.getWhoClicked();
                    INSTANCE.getTaskScheduler().schedule(Tasks.sync(INSTANCE, ctx -> player.closeInventory()));
                    if (this.getPlanetData().getPurchasedPointsToday() >= purchaseConfig.maxPlanetPoints()) {
                        player.sendMessage(ColorUtils.color(MLPMessages.MAX_POINTS_PURCHASE_REACHED.getValue()));
                        return;
                    }

                    player.sendMessage(ColorUtils.color(MLPMessages.TYPE_AMOUNT_POINTS_PURCHASE.getValue()));
                    new ChatCallback<>(player, ChatCallback.Parser.INTEGER)
                            .onCondition(amount -> {
                                if (amount <= 0) {
                                    player.sendMessage(ColorUtils.color(MLPMessages.POSITIVE_NUMBER.getValue()));
                                    this.sounds.get("positive-number").play(player);
                                    return false;
                                }

                                return true;
                            })
                            .onFail(amountStr -> {
                                player.sendMessage(ColorUtils.color(
                                        MLPMessages.NOT_VALID_NUMBER.getValue(),
                                        Placeholder.parsed("input", amountStr)
                                ));
                                sounds.get("not-valid-number").play(player);
                            })
                            .onSuccess(amount ->
                                    this.taskScheduler.schedule(Tasks.sync(INSTANCE, ctx2 -> {
                                        final RemotePlanetData updatedData = this.getPlanetData();
                                        final long pointsToPurchase = Math.min(
                                                updatedData.getPlanetConfig().pointPurchases().maxPlanetPoints() - updatedData.getPurchasedPointsToday(),
                                                amount
                                        );

                                        final MLPEconomyType economyType = MLPEconomyType.MONEY;
                                        final long finalPrice = price * pointsToPurchase;
                                        if (economyType.getBalance(player.getUniqueId()) < finalPrice) {
                                            player.sendMessage(ColorUtils.color(MLPMessages.POINTS_NOT_ENOUGH_MONEY.getValue()));
                                            return;
                                        }

                                        economyType.withdraw(player.getUniqueId(), finalPrice);
                                        final String targetServer = this.remotePlanetManager.getServerByPlanetId(planetId);

                                        final RemotePlanetPlayerPurchasePointEvent remoteEvent = new RemotePlanetPlayerPurchasePointEvent(
                                                this.planetId,
                                                player.getUniqueId(),
                                                Math.toIntExact(pointsToPurchase)
                                        );

                                        // planet is loaded here, so we can normally handle it
                                        if (targetServer == null || targetServer.equals(INSTANCE.getServer().getName())) {
                                            final EventBus<RemoteEvent> localBus = INSTANCE.getLocalEventBus();
                                            localBus.post(remoteEvent);
                                        }else{
                                            final RemoteEventBus eventBus = INSTANCE.getRemoteEventBus();
                                            eventBus.postToServer(remoteEvent, targetServer);
                                        }

                                        player.sendMessage(ColorUtils.color(MLPMessages.BONUS_POINTS_PURCHASED.getValue()));
                                    }))
                            );
                });

        this.addPane(this.pane);
    }

    private RemotePlanetData getPlanetData() {
        final RemotePlanetData remotePlanetData = this.remotePlanetManager.getPlanetDataByPlanetId(this.planetId);
        if (remotePlanetData == null) {
            final PlanetData planetData = INSTANCE.getPlanetDataManager().get(this.planetId, true);
            if (planetData == null) return null;

            return RemotePlanetData.of(planetData);
        }

        return remotePlanetData;
    }
}
