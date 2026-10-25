package com.planetrealms.skyblock.auction_house.task;

import com.planetrealms.skyblock.auction_house.AuctionHouseItem;
import com.planetrealms.skyblock.auction_house.AuctionHouseManager;
import com.planetrealms.skyblock.auction_house.remote.event.ForwardAuctionListingExpireEvent;
import com.planetrealms.skyblock.player.PRPlayer;
import com.planetrealms.skyblock.player.PRPlayerManager;
import com.planetrealms.skyblock.player.remote.RemotePlayerData;
import com.planetrealms.toolkit.date.CustomTimeUnit;
import com.planetrealms.toolkit.task.AbstractTask;
import com.planetrealms.toolkit.task.TaskConfiguration;
import com.planetrealms.toolkit.task.TaskContext;
import com.planetrealms.toolkit.task.Tasks;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

public class AuctionHouseItemExpiryTask extends AbstractTask {
    private final PRPlayerManager playerManager = INSTANCE.getPlayerManager();

    public AuctionHouseItemExpiryTask() {
        super(INSTANCE);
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
        final AuctionHouseManager auctionHouseManager = INSTANCE.getAuctionHouseManager();
        auctionHouseManager.getValues().stream()
                .filter(AuctionHouseItem::isExpired)
                .forEach(item -> auctionHouseManager.removeItemAsync(item, success -> {
                    if (success) {
                        final UUID sellerId = item.getSellerId();
                        final Player player = Bukkit.getPlayer(sellerId);
                        if (player != null) {
                            final PRPlayer prPlayer = this.playerManager.getFromCache(sellerId);
                            prPlayer.addExpiredItem(item);
                            return;
                        }

                        final RemotePlayerData data = this.playerManager.getRemotePlayerData(sellerId);
                        if (data == null) {
                            INSTANCE.getTaskScheduler().schedule(Tasks.async(INSTANCE, ctx -> {
                                final PRPlayer prPlayer = this.playerManager.get(sellerId, false);
                                prPlayer.addExpiredItem(item);
                                this.playerManager.saveValue(prPlayer);
                            }));

                            return;
                        }

                        final String targetServer = this.playerManager.getServerByPlayerId(sellerId);
                        if (targetServer != null)
                            INSTANCE.getRemoteEventBus().postToServer(new ForwardAuctionListingExpireEvent(item), targetServer);
                        else
                            INSTANCE.getRemoteEventBus().post(new ForwardAuctionListingExpireEvent(item));
                    }
                }));
    }
}
