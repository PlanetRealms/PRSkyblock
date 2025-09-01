package gg.mylittleplanet.skyblock.auction_house.task;

import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.skyblock.auction_house.AuctionHouseItem;
import gg.mylittleplanet.skyblock.auction_house.AuctionHouseManager;
import gg.mylittleplanet.skyblock.auction_house.remote.event.RemoteAuctionListingExpireEvent;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import gg.mylittleplanet.skyblock.player.remote.RemotePlayerData;
import gg.mylittleplanet.toolkit.date.CustomTimeUnit;
import gg.mylittleplanet.toolkit.task.AbstractTask;
import gg.mylittleplanet.toolkit.task.TaskConfiguration;
import gg.mylittleplanet.toolkit.task.TaskContext;
import gg.mylittleplanet.toolkit.task.Tasks;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

public class AuctionHouseItemExpiryTask extends AbstractTask {

    private final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();

    public AuctionHouseItemExpiryTask() {
        super(MLPSkyblock.INSTANCE);
    }

    @Override
    protected @NotNull TaskConfiguration createConfiguration() {
        return TaskConfiguration.builder()
                .interval(1L)
                .timeUnit(CustomTimeUnit.SECONDS)
                .async(true)
                .build();
    }

    @Override
    public void execute(@NotNull TaskContext taskContext) {
        final AuctionHouseManager auctionHouseManager = MLPSkyblock.INSTANCE.getAuctionHouseManager();
        auctionHouseManager.getValues().stream()
                .filter(AuctionHouseItem::isExpired)
                .forEach(item -> auctionHouseManager.removeItemAsync(item, success -> {
                    if (success) {
                        final UUID sellerId = item.getSellerId();
                        final Player player = Bukkit.getPlayer(sellerId);
                        if (player != null) {
                            final MLPPlayer mlpPlayer = this.playerManager.getFromCache(sellerId);
                            mlpPlayer.addExpiredItem(item);
                            return;
                        }

                        final RemotePlayerData data = this.playerManager.getRemotePlayerData(sellerId);
                        if (data == null) {
                            INSTANCE.getTaskScheduler().schedule(Tasks.async(INSTANCE, ctx -> {
                                final MLPPlayer mlpPlayer = this.playerManager.get(sellerId, false);
                                mlpPlayer.addExpiredItem(item);
                                this.playerManager.saveValue(mlpPlayer);
                            }));

                            return;
                        }

                        INSTANCE.getRemoteEventBus().post(new RemoteAuctionListingExpireEvent(item));
                    }
                }));
    }
}
