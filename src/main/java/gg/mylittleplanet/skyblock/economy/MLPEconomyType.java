package gg.mylittleplanet.skyblock.economy;

import gg.mylittleplanet.commons.utils.ColorUtils;
import gg.mylittleplanet.skyblock.config.MLPMessages;
import gg.mylittleplanet.skyblock.economy.context.EconomyContext;
import gg.mylittleplanet.skyblock.economy.context.PaymentEconomyContext;
import gg.mylittleplanet.skyblock.message_queue.RemoteEventBus;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import gg.mylittleplanet.skyblock.player.remote.RemotePlayerData;
import gg.mylittleplanet.skyblock.player.remote.event.RemotePlayerCurrencyModifyEvent;
import gg.mylittleplanet.toolkit.task.Tasks;
import lombok.RequiredArgsConstructor;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@RequiredArgsConstructor
public enum MLPEconomyType {
    MONEY,
    EXP,
    STARS;

    public long getBalance(@NotNull UUID uuid) {
        final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();
        if (playerManager.getPlayerNameById(uuid) == null)
            return 0L;

        if (Bukkit.getPlayer(uuid) == null) {
            final RemotePlayerData data = playerManager.getRemotePlayerData(uuid);
            if (data != null) return data.getBalance(this);
        }

        final MLPPlayer player = playerManager.get(uuid, false);
        if (player == null) return 0L;
        return player.getCurrency(this);
    }

    public boolean setBalance(@NotNull UUID uuid, @NotNull EconomyContext context, long value) {
        final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();
        if (playerManager.getPlayerNameById(uuid) == null)
            return false;

        final Player onlinePlayer = Bukkit.getPlayer(uuid);
        boolean offline = onlinePlayer == null;
        if (offline) {
            final String targetServer = playerManager.getServerByPlayerId(uuid);
            if (targetServer != null) {
                final RemoteEventBus remoteEventBus = INSTANCE.getRemoteEventBus();
                remoteEventBus.postToServer(new RemotePlayerCurrencyModifyEvent(uuid, this, context, value), targetServer);
                return true;
            }
        }

        final MLPPlayer player = playerManager.get(uuid, false);
        if (player == null) return false;

        player.setCurrency(this, value);
        if (offline)
            INSTANCE.getTaskScheduler().schedule(Tasks.async(INSTANCE, ctx -> playerManager.saveValue(player)));
        else if (context instanceof PaymentEconomyContext paymentEconomyContext)
            onlinePlayer.sendMessage(ColorUtils.color(
                    MLPMessages.PAYMENT_RECEIVED.get(),
                    Placeholder.parsed("player", playerManager.getPlayerNameById(paymentEconomyContext.getSourceId())),
                    Placeholder.parsed("amount", value + "")
            ));

        return true;
    }

    public boolean withdraw(@NotNull UUID uuid, @NotNull EconomyContext context, long value) {
        final long balance = this.getBalance(uuid);
        if (value > balance) return false;

        return this.setBalance(uuid, context, balance - value);
    }

    public boolean deposit(@NotNull UUID uuid, @NotNull EconomyContext context, long value) {
        final long balance = this.getBalance(uuid);
        return this.setBalance(uuid, context, balance + value);
    }

    private static final MLPEconomyType[] vals = values();

    public @NotNull MLPEconomyType next() {
        return vals[(this.ordinal() + 1) % vals.length];
    }
}