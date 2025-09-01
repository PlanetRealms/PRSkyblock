package gg.mylittleplanet.skyblock.planet.points.gui;

import gg.mylittleplanet.IF.pane.StaticPane;
import gg.mylittleplanet.event.bus.EventBus;
import gg.mylittleplanet.skyblock.config.MLPMessages;
import gg.mylittleplanet.skyblock.economy.MLPEconomyType;
import gg.mylittleplanet.skyblock.gui.ConfigChestInventory;
import gg.mylittleplanet.skyblock.message_queue.RemoteEvent;
import gg.mylittleplanet.skyblock.message_queue.RemoteEventBus;
import gg.mylittleplanet.skyblock.planet.data.PlanetDataManager;
import gg.mylittleplanet.skyblock.planet.points.PlanetPoints;
import gg.mylittleplanet.skyblock.planet.points.config.PlanetPointPurchaseConfig;
import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetData;
import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetManager;
import gg.mylittleplanet.skyblock.planet.remote.event.player.points.RemotePlanetPlayerPurchasePointEvent;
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
    private final PlanetDataManager planetDataManager = INSTANCE.getPlanetDataManager();

    private final StaticPane pane;
    private final @NotNull RemotePlanetData data;
    public PlanetPointsGUI(@NotNull RemotePlanetData data) {
        super("planet_points");
        this.data = data;
        this.pane = new StaticPane(0, 0, 9, this.getRows());
    }

    @Override
    protected void fill() {
        final PlanetPoints points = this.data.getPoints();
        this.setButton(this.pane,
                "points",
                new TagResolver[] {
                        Placeholder.parsed("points", points.getTotalPoints() + ""),
                        Placeholder.parsed("bonus", points.getBonusPoints() + "")
                },
                event -> {}
        );

        final PlanetPointPurchaseConfig purchaseConfig = this.data.getPlanetConfig().pointPurchases();
        final long price = purchaseConfig.planetPointPrice();
        this.setButton(this.pane,
                "buy",
                new TagResolver[] {
                        Placeholder.parsed("price", price + "")
                },
                event -> {
                    final Player player = (Player) event.getWhoClicked();

                    INSTANCE.getTaskScheduler().schedule(Tasks.sync(INSTANCE, ctx -> player.closeInventory()));
                    if (this.data.getPurchasedPointsToday() >= purchaseConfig.maxPlanetPoints()) {
                        player.sendMessage(ColorUtils.color(MLPMessages.MAX_POINTS_PURCHASE_REACHED.getValue()));
                        return;
                    }

                    final MLPEconomyType economyType = MLPEconomyType.MONEY;
                    if (economyType.getBalance(player.getUniqueId()) < price) {
                        player.sendMessage(ColorUtils.color(MLPMessages.POINTS_NOT_ENOUGH_MONEY.getValue()));
                        return;
                    }

                    economyType.withdraw(player.getUniqueId(), price);
                    final UUID planetId = this.data.getPlanetId();
                    final String targetServer = this.remotePlanetManager.getServerByPlanetId(planetId);

                    final RemotePlanetPlayerPurchasePointEvent remoteEvent = new RemotePlanetPlayerPurchasePointEvent(planetId, player.getUniqueId());
                    // planet is loaded here, so we can normally handle it
                    if (targetServer == null || targetServer.equals(INSTANCE.getServer().getName())) {
                        final EventBus<RemoteEvent> localBus = INSTANCE.getLocalEventBus();
                        localBus.post(remoteEvent);
                    }else{
                        final RemoteEventBus eventBus = INSTANCE.getRemoteEventBus();
                        eventBus.postToServer(remoteEvent, targetServer);
                    }

                    player.sendMessage(ColorUtils.color(MLPMessages.BONUS_POINTS_PURCHASED.getValue()));
                });

        this.addPane(this.pane);
    }
}
