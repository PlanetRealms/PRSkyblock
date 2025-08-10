package gg.mylittleplanet.skyblock.player.remote;

import gg.mylittleplanet.skyblock.economy.MLPEconomyType;
import gg.mylittleplanet.skyblock.message_queue.RemoteEventBus;
import gg.mylittleplanet.skyblock.player.remote.event.RemotePlayerCurrencyModifyEvent;
import org.apache.commons.lang3.EnumUtils;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

public class RemotePlayerManager {

    private void setMoney(@NotNull String targetServer, @NotNull UUID uuid, MLPEconomyType economyType, long amount) {
        final RemoteEventBus remoteEventBus = INSTANCE.getRemoteEventBus();
        remoteEventBus.postToServer(new RemotePlayerCurrencyModifyEvent(uuid, economyType, amount), targetServer);
    }

    public void setMoney(@NotNull String targetServer, @NotNull UUID uuid, @NotNull String currency, long amount) {
        if (!EnumUtils.isValidEnum(MLPEconomyType.class, currency)) throw new IllegalArgumentException("Unsupported currency: " + currency);
        final MLPEconomyType economyType = MLPEconomyType.valueOf(currency);

        this.setMoney(targetServer, uuid, economyType, amount);
    }

    public void addMoney(@NotNull String targetServer, @NotNull UUID uuid, @NotNull String currency, long amount) {
        if (!EnumUtils.isValidEnum(MLPEconomyType.class, currency)) throw new IllegalArgumentException("Unsupported currency: " + currency);
        final MLPEconomyType economyType = MLPEconomyType.valueOf(currency);

        final long value = economyType.getBalance(uuid);
        this.setMoney(targetServer, uuid, economyType, value + amount);
    }

    public void removeMoney(@NotNull String targetServer, @NotNull UUID uuid, @NotNull String currency, long amount) {
        if (!EnumUtils.isValidEnum(MLPEconomyType.class, currency)) throw new IllegalArgumentException("Unsupported currency: " + currency);
        final MLPEconomyType economyType = MLPEconomyType.valueOf(currency);

        final long balance = economyType.getBalance(uuid);
        amount = Math.max(balance - amount, 0);

        this.setMoney(targetServer, uuid, economyType, amount);
    }
}
