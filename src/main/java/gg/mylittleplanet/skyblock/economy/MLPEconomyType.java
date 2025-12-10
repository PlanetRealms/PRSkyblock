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

    /**
     * Format the balance of a player's economy value.
     * @param uuid Player ID
     * @return Formatted string
     */
    public @NotNull String getBalanceFormatted(@NotNull UUID uuid) {
        return INSTANCE.getCompactNumberFormat().format(this.getBalance(uuid));
    }

    /**
     * Get the balance from an economy type.
     * @param uuid Player ID
     * @return Balance of the player, -1 if not found
     */
    public long getBalance(@NotNull UUID uuid) {
        final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();
        if (playerManager.getPlayerNameById(uuid) == null)
            return -1;

        final RemotePlayerData data = playerManager.getRemotePlayerData(uuid, true);
        if (data != null)
            return data.getBalance(this);

        return -1;
    }

    /**
     * Set the balance of a player.
     * @param uuid Player ID
     * @param context Economy context - this can be extended to add more information about a transaction.
     * @param value Value to set it to
     * @return Whether it was successful or not
     */
    public boolean setBalance(@NotNull UUID uuid, @NotNull EconomyContext context, long value) {
        final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();
        if (playerManager.getPlayerNameById(uuid) == null)
            return false;

        final long prevValue = this.getBalance(uuid);

        final String targetServer = playerManager.getServerByPlayerId(uuid);
        if (targetServer != null && !targetServer.equals(INSTANCE.getServerId())) {
            final RemoteEventBus remoteEventBus = INSTANCE.getRemoteEventBus();
            remoteEventBus.postToServer(new RemotePlayerCurrencyModifyEvent(uuid, this, context, prevValue, value), targetServer);
            return true;
        }

        final MLPPlayer player = playerManager.get(uuid, false);
        if (player == null) return false;

        player.setCurrency(this, value);

        final Player bPlayer = Bukkit.getPlayer(uuid);
        if (bPlayer == null)
            INSTANCE.getTaskScheduler().schedule(Tasks.async(INSTANCE, ctx -> playerManager.saveValue(player)));
        else if (context instanceof PaymentEconomyContext paymentEconomyContext)
            bPlayer.sendMessage(ColorUtils.color(
                    MLPMessages.PAYMENT_RECEIVED.get(),
                    Placeholder.parsed("player", playerManager.getPlayerNameByIdSafe(paymentEconomyContext.getSourceId())),
                    Placeholder.parsed("amount", (value - prevValue) + "")
            ));

        return true;
    }

    /**
     * Withdraw an amount from a player.
     * @param uuid Player ID
     * @param context Economy context - this can be extended to add more information about a transaction.
     * @param value Value to withdraw
     * @return Whether it was successful or not
     */
    public boolean withdraw(@NotNull UUID uuid, @NotNull EconomyContext context, long value) {
        final long balance = this.getBalance(uuid);
        if (balance < 0 || value > balance) return false;

        long newBalance;
        try {
            newBalance = Math.max(0L, Math.subtractExact(balance, value));
        } catch (ArithmeticException ex) {
            // underflow -> clamp to 0
            newBalance = 0L;
        }

        return this.setBalance(uuid, context, newBalance);
    }

    /**
     * Deposit an amount into a player's account.
     * @param uuid Player ID
     * @param context Economy context - this can be extended to add more information about a transaction.
     * @param value Value to deposit
     * @return Whether it was successful or not
     */
    public boolean deposit(@NotNull UUID uuid, @NotNull EconomyContext context, long value) {
        final long balance = this.getBalance(uuid);
        if (balance < 0) return false;

        long newBalance;
        try {
            newBalance = Math.addExact(balance, value);
        } catch (ArithmeticException ex) {
            // overflow -> clamp to max
            newBalance = Long.MAX_VALUE;
        }

        return this.setBalance(uuid, context, newBalance);
    }

    private static final MLPEconomyType[] vals = values();

    public @NotNull MLPEconomyType next() {
        return vals[(this.ordinal() + 1) % vals.length];
    }
}