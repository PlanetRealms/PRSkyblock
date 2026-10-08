package com.planetrealms.skyblock.economy.vault;

import com.planetrealms.skyblock.PRSkyblock;
import com.planetrealms.skyblock.economy.PREconomyType;
import com.planetrealms.skyblock.economy.context.EconomyAction;
import com.planetrealms.skyblock.economy.context.EconomyContext;
import com.planetrealms.skyblock.player.PRPlayerManager;
import net.milkbowl.vault.economy.AbstractEconomy;
import net.milkbowl.vault.economy.Economy;
import net.milkbowl.vault.economy.EconomyResponse;
import net.milkbowl.vault.economy.EconomyResponse.ResponseType;
import org.bukkit.OfflinePlayer;
import org.bukkit.plugin.ServicePriority;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Locale;
import java.util.UUID;

/**
 * Legacy Vault economy bridge for plugins that do not support VaultUnlocked v2.
 * Only PlanetRealms MONEY is exposed, because legacy Vault has no multi-currency API.
 *
 * <p>Legacy Vault represents balances as doubles. Whole-number transactions
 * beyond 2^53 are rejected to avoid silently losing precision.</p>
 */
@SuppressWarnings("deprecation")
public final class LegacyVaultEconomy extends AbstractEconomy {
    private static final long MAX_EXACT_DOUBLE_INTEGER = 1L << 53;
    private static final @NotNull EconomyContext CONTEXT = new EconomyContext(EconomyAction.VAULT_CHANGE);

    private final @NotNull PRSkyblock plugin;
    private final @NotNull PRPlayerManager playerManager;

    public LegacyVaultEconomy(@NotNull PRSkyblock plugin) {
        this.plugin = plugin;
        this.playerManager = plugin.getPlayerManager();
    }

    public void register() {
        this.plugin.getServer().getServicesManager().register(
                Economy.class,
                this,
                this.plugin,
                ServicePriority.Highest
        );
    }

    @Override
    public boolean isEnabled() {
        return this.plugin.isEnabled();
    }

    @Override
    public @NotNull String getName() {
        return this.plugin.getName();
    }

    @Override
    public boolean hasBankSupport() {
        return false;
    }

    @Override
    public int fractionalDigits() {
        return 0;
    }

    @Override
    public @NotNull String format(double amount) {
        return String.format(Locale.ROOT, "%.0f Money", amount);
    }

    @Override
    public @NotNull String currencyNamePlural() {
        return "Money";
    }

    @Override
    public @NotNull String currencyNameSingular() {
        return "Money";
    }

    private @Nullable UUID resolve(@Nullable String playerName) {
        return playerName == null ? null : this.playerManager.getPlayerIdByName(playerName);
    }

    private boolean exists(@Nullable UUID uuid) {
        return uuid != null && this.playerManager.getPlayerNameById(uuid) != null;
    }

    @Override
    public boolean hasAccount(String playerName) {
        return this.exists(this.resolve(playerName));
    }

    @Override
    public boolean hasAccount(String playerName, String worldName) {
        return this.hasAccount(playerName);
    }

    @Override
    public boolean hasAccount(OfflinePlayer player) {
        return this.exists(player.getUniqueId());
    }

    @Override
    public boolean hasAccount(OfflinePlayer player, String worldName) {
        return this.hasAccount(player);
    }

    private double balance(@Nullable UUID uuid) {
        if (!this.exists(uuid)) return 0D;
        return Math.max(0L, PREconomyType.MONEY.getBalance(uuid));
    }

    @Override
    public double getBalance(String playerName) {
        return this.balance(this.resolve(playerName));
    }

    @Override
    public double getBalance(String playerName, String world) {
        return this.getBalance(playerName);
    }

    @Override
    public double getBalance(OfflinePlayer player) {
        return this.balance(player.getUniqueId());
    }

    @Override
    public double getBalance(OfflinePlayer player, String world) {
        return this.getBalance(player);
    }

    private static boolean validAmount(double amount) {
        return Double.isFinite(amount)
                && amount >= 0D
                && amount <= MAX_EXACT_DOUBLE_INTEGER
                && Math.rint(amount) == amount;
    }

    private boolean has(@Nullable UUID uuid, double amount) {
        return this.exists(uuid) && validAmount(amount) && this.balance(uuid) >= amount;
    }

    @Override
    public boolean has(String playerName, double amount) {
        return this.has(this.resolve(playerName), amount);
    }

    @Override
    public boolean has(String playerName, String worldName, double amount) {
        return this.has(playerName, amount);
    }

    @Override
    public boolean has(OfflinePlayer player, double amount) {
        return this.has(player.getUniqueId(), amount);
    }

    @Override
    public boolean has(OfflinePlayer player, String worldName, double amount) {
        return this.has(player, amount);
    }

    private @NotNull EconomyResponse response(
            double amount,
            double balance,
            @NotNull ResponseType type,
            @NotNull String error
    ) {
        return new EconomyResponse(amount, balance, type, error);
    }

    private @NotNull EconomyResponse transaction(@Nullable UUID uuid, double amount, boolean deposit) {
        if (!this.exists(uuid))
            return this.response(0D, 0D, ResponseType.FAILURE, "Account not found.");

        final double initial = this.balance(uuid);
        if (!validAmount(amount))
            return this.response(0D, initial, ResponseType.FAILURE, "Amount must be a non-negative, exactly representable whole number.");

        // The legacy double API cannot safely represent larger account balances.
        if (initial > MAX_EXACT_DOUBLE_INTEGER)
            return this.response(0D, initial, ResponseType.FAILURE, "Balance exceeds legacy Vault's exact integer range.");

        final long delta = (long) amount;
        if (!deposit && delta > (long) initial)
            return this.response(0D, initial, ResponseType.FAILURE, "Insufficient funds.");

        if (deposit && initial + amount > MAX_EXACT_DOUBLE_INTEGER)
            return this.response(0D, initial, ResponseType.FAILURE, "Balance exceeds legacy Vault's exact integer range.");

        if (delta == 0L)
            return this.response(0D, initial, ResponseType.SUCCESS, "");

        try {
            final boolean successful = (deposit
                    ? PREconomyType.MONEY.deposit(uuid, CONTEXT, delta)
                    : PREconomyType.MONEY.withdraw(uuid, CONTEXT, delta)).join();
            if (!successful)
                return this.response(0D, this.balance(uuid), ResponseType.FAILURE, "Currency modification failed.");

            return this.response(amount, deposit ? initial + amount : initial - amount, ResponseType.SUCCESS, "");
        } catch (RuntimeException exception) {
            return this.response(0D, this.balance(uuid), ResponseType.FAILURE, "Currency modification failed.");
        }
    }

    @Override
    public @NotNull EconomyResponse withdrawPlayer(String playerName, double amount) {
        return this.transaction(this.resolve(playerName), amount, false);
    }

    @Override
    public @NotNull EconomyResponse withdrawPlayer(String playerName, String worldName, double amount) {
        return this.withdrawPlayer(playerName, amount);
    }

    @Override
    public @NotNull EconomyResponse withdrawPlayer(OfflinePlayer player, double amount) {
        return this.transaction(player.getUniqueId(), amount, false);
    }

    @Override
    public @NotNull EconomyResponse withdrawPlayer(OfflinePlayer player, String worldName, double amount) {
        return this.withdrawPlayer(player, amount);
    }

    @Override
    public @NotNull EconomyResponse depositPlayer(String playerName, double amount) {
        return this.transaction(this.resolve(playerName), amount, true);
    }

    @Override
    public @NotNull EconomyResponse depositPlayer(String playerName, String worldName, double amount) {
        return this.depositPlayer(playerName, amount);
    }

    @Override
    public @NotNull EconomyResponse depositPlayer(OfflinePlayer player, double amount) {
        return this.transaction(player.getUniqueId(), amount, true);
    }

    @Override
    public @NotNull EconomyResponse depositPlayer(OfflinePlayer player, String worldName, double amount) {
        return this.depositPlayer(player, amount);
    }

    private @NotNull EconomyResponse unsupportedBank() {
        return this.response(0D, 0D, ResponseType.NOT_IMPLEMENTED, "Bank accounts are not supported.");
    }

    @Override
    public @NotNull EconomyResponse createBank(String name, String player) {
        return this.unsupportedBank();
    }

    @Override
    public @NotNull EconomyResponse deleteBank(String name) {
        return this.unsupportedBank();
    }

    @Override
    public @NotNull EconomyResponse bankBalance(String name) {
        return this.unsupportedBank();
    }

    @Override
    public @NotNull EconomyResponse bankHas(String name, double amount) {
        return this.unsupportedBank();
    }

    @Override
    public @NotNull EconomyResponse bankWithdraw(String name, double amount) {
        return this.unsupportedBank();
    }

    @Override
    public @NotNull EconomyResponse bankDeposit(String name, double amount) {
        return this.unsupportedBank();
    }

    @Override
    public @NotNull EconomyResponse isBankOwner(String name, String playerName) {
        return this.unsupportedBank();
    }

    @Override
    public @NotNull EconomyResponse isBankMember(String name, String playerName) {
        return this.unsupportedBank();
    }

    @Override
    public @NotNull List<String> getBanks() {
        return List.of();
    }

    @Override
    public boolean createPlayerAccount(String playerName) {
        // PRPlayer records are created by PlanetRealms' player load workflow.
        return this.hasAccount(playerName);
    }

    @Override
    public boolean createPlayerAccount(String playerName, String worldName) {
        return this.createPlayerAccount(playerName);
    }

    @Override
    public boolean createPlayerAccount(OfflinePlayer player) {
        return this.hasAccount(player);
    }

    @Override
    public boolean createPlayerAccount(OfflinePlayer player, String worldName) {
        return this.createPlayerAccount(player);
    }
}
