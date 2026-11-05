package com.planetrealms.skyblock.economy;

import com.planetrealms.commons.utils.ColorUtils;
import com.planetrealms.protocol.logging.DebugSourceImpl;
import com.planetrealms.skyblock.config.PRMessages;
import com.planetrealms.skyblock.economy.context.EconomyContext;
import com.planetrealms.skyblock.economy.context.PaymentEconomyContext;
import com.planetrealms.skyblock.player.PRPlayer;
import com.planetrealms.skyblock.player.PRPlayerManager;
import com.planetrealms.skyblock.player.remote.RemotePlayerData;
import com.planetrealms.skyblock.player.remote.communication.PlayerCurrencyModifyRequest;
import com.planetrealms.protocol.communication.BackendCommunicator;
import com.planetrealms.skyblock.server.remote.BackendRequestExecutor;
import com.planetrealms.toolkit.task.Tasks;
import lombok.RequiredArgsConstructor;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;
import java.util.concurrent.CompletableFuture;

import static com.planetrealms.skyblock.PRSkyblock.DEBUG_LOGGER;
import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@RequiredArgsConstructor
public enum PREconomyType {
    MONEY;

    // Loaded on first use, not during enum initialization (which may happen before plugin startup).
    private static final class ExecutorHolder {
        private static final BackendRequestExecutor EXECUTOR = INSTANCE.getBackendRequestExecutor();
    }
    
    public @NotNull String getBalanceFormatted(@NotNull UUID uuid) {
        return INSTANCE.getCompactNumberFormat().format(this.getBalance(uuid));
    }

    public long getBalance(@NotNull UUID uuid) {
        final PRPlayerManager playerManager = INSTANCE.getPlayerManager();
        if (playerManager.getPlayerNameById(uuid) == null)
            return -1;

        final RemotePlayerData data = playerManager.getRemotePlayerData(uuid, true);
        if (data != null)
            return data.getBalance(this);

        return -1;
    }

    public @NotNull CompletableFuture<@NotNull Boolean> setBalance(@NotNull UUID uuid, @NotNull EconomyContext context, long value) {
        final PRPlayerManager playerManager = INSTANCE.getPlayerManager();
        if (playerManager.getPlayerNameById(uuid) == null)
            return CompletableFuture.completedFuture(false);

        final long prevValue = this.getBalance(uuid);

        final String targetServer = playerManager.getServerByPlayerId(uuid);
        if (targetServer != null && !targetServer.equals(INSTANCE.getServerId())) {
            final BackendCommunicator communicator = INSTANCE.getCommunicator();
            return ExecutorHolder.EXECUTOR.forward(targetServer, new PlayerCurrencyModifyRequest(uuid, this, context, prevValue, value))
                    .exceptionally(ex -> {
                        DEBUG_LOGGER.error(
                                DebugSourceImpl.PLAYER_ECONOMY,
                                String.format("Failed to set balance for player %s on server %s: %s", uuid, targetServer, ex.getMessage()),
                                ex
                        );
                        return false;
                    });
        }

        final PRPlayer player = playerManager.get(uuid, false);
        if (player == null)
            return CompletableFuture.completedFuture(false);

        player.setCurrency(this, value);

        final Player bPlayer = Bukkit.getPlayer(uuid);
        if (bPlayer == null)
            INSTANCE.getTaskScheduler().schedule(Tasks.async(INSTANCE, ctx -> playerManager.saveValue(player)));
        else if (context instanceof PaymentEconomyContext paymentEconomyContext)
            bPlayer.sendMessage(ColorUtils.color(
                    PRMessages.PAYMENT_RECEIVED.get(),
                    Placeholder.parsed("player", playerManager.getPlayerNameByIdSafe(paymentEconomyContext.getSourceId())),
                    Placeholder.parsed("amount", (value - prevValue) + "")
            ));

        return CompletableFuture.completedFuture(true);
    }

    public @NotNull CompletableFuture<@NotNull Boolean> withdraw(@NotNull UUID uuid, @NotNull EconomyContext context, long value) {
        final long balance = this.getBalance(uuid);
        if (balance < 0 || value > balance)
            return CompletableFuture.completedFuture(false);

        long newBalance;
        try {
            newBalance = Math.max(0L, Math.subtractExact(balance, value));
        } catch (ArithmeticException ex) {
            // underflow -> clamp to 0
            newBalance = 0L;
        }

        return this.setBalance(uuid, context, newBalance);
    }

    public @NotNull CompletableFuture<@NotNull Boolean> deposit(@NotNull UUID uuid, @NotNull EconomyContext context, long value) {
        final long balance = this.getBalance(uuid);
        if (balance < 0) 
            return CompletableFuture.completedFuture(false);

        long newBalance;
        try {
            newBalance = Math.addExact(balance, value);
        } catch (ArithmeticException ex) {
            // overflow -> clamp to max
            newBalance = Long.MAX_VALUE;
        }

        return this.setBalance(uuid, context, newBalance);
    }

    private static final PREconomyType[] vals = values();

    public @NotNull PREconomyType next() {
        return vals[(this.ordinal() + 1) % vals.length];
    }
}