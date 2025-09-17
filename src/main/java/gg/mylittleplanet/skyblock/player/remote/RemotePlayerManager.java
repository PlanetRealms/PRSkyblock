package gg.mylittleplanet.skyblock.player.remote;

import gg.mylittleplanet.skyblock.economy.MLPEconomyType;
import gg.mylittleplanet.skyblock.message_queue.RemoteEventBus;
import gg.mylittleplanet.skyblock.player.remote.event.RemotePlayerCurrencyModifyEvent;
import gg.mylittleplanet.skyblock.player.remote.event.RemotePlayerTeleportEvent;
import gg.mylittleplanet.toolkit.mongo.type.LocationData;
import lombok.RequiredArgsConstructor;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@RequiredArgsConstructor
public class RemotePlayerManager {

    public void setCurrency(@NotNull String targetServer, @NotNull UUID uuid, @NotNull MLPEconomyType economyType, long amount) {
        final RemoteEventBus remoteEventBus = INSTANCE.getRemoteEventBus();
        remoteEventBus.postToServer(new RemotePlayerCurrencyModifyEvent(uuid, economyType, amount), targetServer);
    }

    public void addCurrency(@NotNull String targetServer, @NotNull UUID uuid, @NotNull MLPEconomyType economyType, long amount) {
        final long value = economyType.getBalance(uuid);
        this.setCurrency(targetServer, uuid, economyType, value + amount);
    }

    public void removeCurrency(@NotNull String targetServer, @NotNull UUID uuid, @NotNull MLPEconomyType economyType, long amount) {
        final long balance = economyType.getBalance(uuid);
        amount = Math.max(balance - amount, 0);

        this.setCurrency(targetServer, uuid, economyType, amount);
    }

    public void teleportToRemoteLocation(@NotNull String targetServer, @NotNull Player player, @NotNull LocationData locationData) {
        final RemoteEventBus remoteEventBus = INSTANCE.getRemoteEventBus();
        remoteEventBus.postToServer(new RemotePlayerTeleportEvent(player.getUniqueId(), locationData), targetServer);
        INSTANCE.getPluginMessagingChannel().sendToServer(player, targetServer);
    }
}
