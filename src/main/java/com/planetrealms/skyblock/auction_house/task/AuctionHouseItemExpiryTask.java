package com.planetrealms.skyblock.auction_house.task;

import com.planetrealms.skyblock.auction_house.AuctionHouseItem;
import com.planetrealms.skyblock.auction_house.AuctionHouseManager;
import com.planetrealms.skyblock.player.PRPlayer;
import com.planetrealms.skyblock.player.PRPlayerManager;
import com.planetrealms.toolkit.date.CustomTimeUnit;
import com.planetrealms.toolkit.task.AbstractTask;
import com.planetrealms.toolkit.task.TaskConfiguration;
import com.planetrealms.toolkit.task.TaskContext;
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
                .forEach(item -> {
                    final UUID sellerId = item.getSellerId();
                    final String playerServer = playerManager.getServerByPlayerId(sellerId);

                    if (playerServer != null) {
                        // other server where the player is currently connected will handle the expiration, so we skip it here
                        // we should then get back an event too to remvoe it from the ah listings
                        if (!playerServer.equals(INSTANCE.getServerId()))
                            return;
                       
                        // current server needs to handle it
                        final PRPlayer prPlayer = this.playerManager.getFromCache(sellerId);
                        prPlayer.addExpiredItem(item);
                        return;
                    }

                    // FIXME this is an issue. If player is offline we don't know which server should handle the expiration.
                    //  This will probs need to send an event to the upstream and that one will select a server and keep trying until it finds one that is online and can handle the expiration
                });
    }
}
