package com.planetrealms.skyblock.economy.vault;

import com.planetrealms.skyblock.PRSkyblock;
import com.planetrealms.skyblock.economy.PREconomyType;
import com.planetrealms.skyblock.economy.context.EconomyAction;
import com.planetrealms.skyblock.economy.context.EconomyContext;
import com.planetrealms.skyblock.player.PRPlayer;
import com.planetrealms.skyblock.player.PRPlayerManager;
import net.milkbowl.vault2.economy.AccountPermission;
import net.milkbowl.vault2.economy.Economy;
import net.milkbowl.vault2.economy.EconomyResponse;
import net.milkbowl.vault2.economy.EconomyResponse.ResponseType;
import org.bukkit.plugin.ServicePriority;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Collection;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.OptionalLong;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * VaultUnlocked economy provider backed by PlanetRealms player currencies.
 *
 * <p>The provider exposes every {@link PREconomyType} as a VaultUnlocked
 * currency, using lower-case enum names as stable currency identifiers. Player
 * balances remain owned by the existing PlanetRealms economy implementation so
 * cross-server synchronization, persistence, and leaderboard updates continue
 * to use the same code paths as native economy operations.</p>
 *
 * <p>PlanetRealms currencies are whole-number currencies backed by {@code long}
 * values. Fractional, negative, and out-of-range VaultUnlocked transactions are
 * rejected instead of rounded.</p>
 */
public final class VaultUnlockedEconomy implements Economy {
    private static final @NotNull PREconomyType DEFAULT_CURRENCY = PREconomyType.MONEY;
    private static final @NotNull EconomyContext VAULT_CONTEXT = new EconomyContext(EconomyAction.VAULT_CHANGE);
    private static final @NotNull Map<@NotNull String, @NotNull PREconomyType> CURRENCIES = Arrays.stream(PREconomyType.values())
            .collect(Collectors.toUnmodifiableMap(
                    VaultUnlockedEconomy::getCurrencyId,
                    Function.identity()
            ));

    private final @NotNull PRSkyblock plugin;
    private final @NotNull PRPlayerManager playerManager;

    public VaultUnlockedEconomy(@NotNull PRSkyblock plugin) {
        this.plugin = plugin;
        this.playerManager = plugin.getPlayerManager();
    }

    /**
     * Registers this provider with Bukkit's services manager.
     */
    public void register() {
        this.plugin.getServer()
                .getServicesManager()
                .register(Economy.class, this, this.plugin, ServicePriority.Highest);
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
    public boolean hasSharedAccountSupport() {
        return false;
    }

    @Override
    public boolean hasMultiCurrencySupport() {
        return true;
    }

    @Override
    public int fractionalDigits(@NotNull String pluginName) {
        return 0;
    }

    @Override
    public int fractionalDigits(
            @NotNull String pluginName,
            @NotNull String currency
    ) {
        return 0;
    }

    @Override
    @Deprecated
    public @NotNull String format(@NotNull BigDecimal amount) {
        return this.formatAmount(amount, DEFAULT_CURRENCY);
    }

    @Override
    public @NotNull String format(
            @NotNull String pluginName,
            @NotNull BigDecimal amount
    ) {
        return this.formatAmount(amount, DEFAULT_CURRENCY);
    }

    @Override
    @Deprecated
    public @NotNull String format(
            @NotNull BigDecimal amount,
            @NotNull String currency
    ) {
        return this.formatCurrency(amount, currency);
    }

    @Override
    public @NotNull String format(
            @NotNull String pluginName,
            @NotNull BigDecimal amount,
            @NotNull String currency
    ) {
        return this.formatCurrency(amount, currency);
    }

    @Override
    public boolean hasCurrency(@NotNull String currency) {
        return this.getCurrency(currency) != null;
    }

    @Override
    public @NotNull String getDefaultCurrency(@NotNull String pluginName) {
        return getCurrencyId(DEFAULT_CURRENCY);
    }

    @Override
    public @NotNull String defaultCurrencyNamePlural(@NotNull String pluginName) {
        return this.getCurrencyName(DEFAULT_CURRENCY, true);
    }

    @Override
    public @NotNull String defaultCurrencyNameSingular(@NotNull String pluginName) {
        return this.getCurrencyName(DEFAULT_CURRENCY, false);
    }

    @Override
    public @NotNull Collection<String> currencies() {
        return CURRENCIES.keySet();
    }

    @Override
    @Deprecated
    public boolean createAccount(
            @NotNull UUID accountID,
            @NotNull String name
    ) {
        return false;
    }

    @Override
    public boolean createAccount(
            @NotNull UUID accountID,
            @NotNull String name,
            boolean player
    ) {
        return false;
    }

    @Override
    @Deprecated
    public boolean createAccount(
            @NotNull UUID accountID,
            @NotNull String name,
            @NotNull String worldName
    ) {
        return false;
    }

    @Override
    public boolean createAccount(
            @NotNull UUID accountID,
            @NotNull String name,
            @NotNull String worldName,
            boolean player
    ) {
        return false;
    }

    @Override
    public @NotNull Map<UUID, String> getUUIDNameMap() {
        return Map.copyOf(this.playerManager.getAllDatabasePlayers());
    }

    @Override
    public @NotNull Optional<String> getAccountName(@NotNull UUID accountID) {
        return Optional.ofNullable(this.playerManager.getPlayerNameById(accountID));
    }

    @Override
    public boolean hasAccount(@NotNull UUID accountID) {
        return this.playerManager.getPlayerNameById(accountID) != null;
    }

    @Override
    public boolean hasAccount(
            @NotNull UUID accountID,
            @NotNull String worldName
    ) {
        return this.hasAccount(accountID);
    }

    @Override
    public boolean renameAccount(
            @NotNull UUID accountID,
            @NotNull String name
    ) {
        return this.renameExistingAccount(accountID, name);
    }

    @Override
    public boolean renameAccount(
            @NotNull String pluginName,
            @NotNull UUID accountID,
            @NotNull String name
    ) {
        return this.renameExistingAccount(accountID, name);
    }

    @Override
    public boolean deleteAccount(
            @NotNull String pluginName,
            @NotNull UUID accountID
    ) {
        // Economy accounts are part of the complete PRPlayer record. Deleting an
        // economy account must never purge unrelated player data.
        return false;
    }

    @Override
    public boolean accountSupportsCurrency(
            @NotNull String pluginName,
            @NotNull UUID accountID,
            @NotNull String currency
    ) {
        return this.hasAccount(accountID) && this.hasCurrency(currency);
    }

    @Override
    public boolean accountSupportsCurrency(
            @NotNull String pluginName,
            @NotNull UUID accountID,
            @NotNull String currency,
            @NotNull String world
    ) {
        return this.accountSupportsCurrency(pluginName, accountID, currency);
    }

    @Override
    @Deprecated
    public @NotNull BigDecimal getBalance(
            @NotNull String pluginName,
            @NotNull UUID accountID
    ) {
        return this.getBalance(accountID, DEFAULT_CURRENCY);
    }

    @Override
    @Deprecated
    public @NotNull BigDecimal getBalance(
            @NotNull String pluginName,
            @NotNull UUID accountID,
            @NotNull String world
    ) {
        return this.getBalance(accountID, DEFAULT_CURRENCY);
    }

    @Override
    @Deprecated
    public @NotNull BigDecimal getBalance(
            @NotNull String pluginName,
            @NotNull UUID accountID,
            @NotNull String world,
            @NotNull String currency
    ) {
        final PREconomyType economyType = this.getCurrency(currency);
        if (economyType == null)
            return BigDecimal.ZERO;

        return this.getBalance(accountID, economyType);
    }

    @Override
    public boolean has(
            @NotNull String pluginName,
            @NotNull UUID accountID,
            @NotNull BigDecimal amount
    ) {
        return this.hasAmount(accountID, DEFAULT_CURRENCY, amount);
    }

    @Override
    public boolean has(
            @NotNull String pluginName,
            @NotNull UUID accountID,
            @NotNull String worldName,
            @NotNull BigDecimal amount
    ) {
        return this.hasAmount(accountID, DEFAULT_CURRENCY, amount);
    }

    @Override
    public boolean has(
            @NotNull String pluginName,
            @NotNull UUID accountID,
            @NotNull String worldName,
            @NotNull String currency,
            @NotNull BigDecimal amount
    ) {
        final PREconomyType economyType = this.getCurrency(currency);
        if (economyType == null)
            return false;

        return this.hasAmount(accountID, economyType, amount);
    }

    @Override
    public @NotNull EconomyResponse canWithdraw(
            @NotNull String pluginName,
            @NotNull UUID accountID,
            @NotNull BigDecimal amount
    ) {
        return this.canWithdraw(accountID, DEFAULT_CURRENCY, amount);
    }

    @Override
    public @NotNull EconomyResponse canWithdraw(
            @NotNull String pluginName,
            @NotNull UUID accountID,
            @NotNull String worldName,
            @NotNull BigDecimal amount
    ) {
        return this.canWithdraw(accountID, DEFAULT_CURRENCY, amount);
    }

    @Override
    public @NotNull EconomyResponse canWithdraw(
            @NotNull String pluginName,
            @NotNull UUID accountID,
            @NotNull String worldName,
            @NotNull String currency,
            @NotNull BigDecimal amount
    ) {
        final PREconomyType economyType = this.getCurrency(currency);
        if (economyType == null)
            return this.failure(amount, 0L, "Unknown currency.");

        return this.canWithdraw(accountID, economyType, amount);
    }

    @Override
    public @NotNull EconomyResponse withdraw(
            @NotNull String pluginName,
            @NotNull UUID accountID,
            @NotNull BigDecimal amount
    ) {
        return this.withdraw(accountID, DEFAULT_CURRENCY, amount);
    }

    @Override
    public @NotNull EconomyResponse withdraw(
            @NotNull String pluginName,
            @NotNull UUID accountID,
            @NotNull String worldName,
            @NotNull BigDecimal amount
    ) {
        return this.withdraw(accountID, DEFAULT_CURRENCY, amount);
    }

    @Override
    public @NotNull EconomyResponse withdraw(
            @NotNull String pluginName,
            @NotNull UUID accountID,
            @NotNull String worldName,
            @NotNull String currency,
            @NotNull BigDecimal amount
    ) {
        final PREconomyType economyType = this.getCurrency(currency);
        if (economyType == null)
            return this.failure(amount, 0L, "Unknown currency.");

        return this.withdraw(accountID, economyType, amount);
    }

    @Override
    public @NotNull EconomyResponse canDeposit(
            @NotNull String pluginName,
            @NotNull UUID accountID,
            @NotNull BigDecimal amount
    ) {
        return this.canDeposit(accountID, DEFAULT_CURRENCY, amount);
    }

    @Override
    public @NotNull EconomyResponse canDeposit(
            @NotNull String pluginName,
            @NotNull UUID accountID,
            @NotNull String worldName,
            @NotNull BigDecimal amount
    ) {
        return this.canDeposit(accountID, DEFAULT_CURRENCY, amount);
    }

    @Override
    public @NotNull EconomyResponse canDeposit(
            @NotNull String pluginName,
            @NotNull UUID accountID,
            @NotNull String worldName,
            @NotNull String currency,
            @NotNull BigDecimal amount
    ) {
        final PREconomyType economyType = this.getCurrency(currency);
        if (economyType == null)
            return this.failure(amount, 0L, "Unknown currency.");

        return this.canDeposit(accountID, economyType, amount);
    }

    @Override
    public @NotNull EconomyResponse deposit(
            @NotNull String pluginName,
            @NotNull UUID accountID,
            @NotNull BigDecimal amount
    ) {
        return this.deposit(accountID, DEFAULT_CURRENCY, amount);
    }

    @Override
    public @NotNull EconomyResponse deposit(
            @NotNull String pluginName,
            @NotNull UUID accountID,
            @NotNull String worldName,
            @NotNull BigDecimal amount
    ) {
        return this.deposit(accountID, DEFAULT_CURRENCY, amount);
    }

    @Override
    public @NotNull EconomyResponse deposit(
            @NotNull String pluginName,
            @NotNull UUID accountID,
            @NotNull String worldName,
            @NotNull String currency,
            @NotNull BigDecimal amount
    ) {
        final PREconomyType economyType = this.getCurrency(currency);
        if (economyType == null)
            return this.failure(amount, 0L, "Unknown currency.");

        return this.deposit(accountID, economyType, amount);
    }

    @Override
    public boolean createSharedAccount(
            @NotNull String pluginName,
            @NotNull UUID accountID,
            @NotNull String name,
            @NotNull UUID owner
    ) {
        return false;
    }

    @Override
    public boolean isAccountOwner(
            @NotNull String pluginName,
            @NotNull UUID accountID,
            @NotNull UUID uuid
    ) {
        return false;
    }

    @Override
    public boolean setOwner(
            @NotNull String pluginName,
            @NotNull UUID accountID,
            @NotNull UUID uuid
    ) {
        return false;
    }

    @Override
    public boolean isAccountMember(
            @NotNull String pluginName,
            @NotNull UUID accountID,
            @NotNull UUID uuid
    ) {
        return false;
    }

    @Override
    public boolean addAccountMember(
            @NotNull String pluginName,
            @NotNull UUID accountID,
            @NotNull UUID uuid
    ) {
        return false;
    }

    @Override
    public boolean addAccountMember(
            @NotNull String pluginName,
            @NotNull UUID accountID,
            @NotNull UUID uuid,
            @NotNull AccountPermission... initialPermissions
    ) {
        return false;
    }

    @Override
    public boolean removeAccountMember(
            @NotNull String pluginName,
            @NotNull UUID accountID,
            @NotNull UUID uuid
    ) {
        return false;
    }

    @Override
    public boolean hasAccountPermission(
            @NotNull String pluginName,
            @NotNull UUID accountID,
            @NotNull UUID uuid,
            @NotNull AccountPermission permission
    ) {
        return false;
    }

    @Override
    public boolean updateAccountPermission(
            @NotNull String pluginName,
            @NotNull UUID accountID,
            @NotNull UUID uuid,
            @NotNull AccountPermission permission,
            boolean value
    ) {
        return false;
    }

    private @NotNull EconomyResponse canWithdraw(
            @NotNull UUID accountID,
            @NotNull PREconomyType economyType,
            @NotNull BigDecimal amount
    ) {
        if (!this.hasAccount(accountID))
            return this.failure(amount, 0L, "Account not found.");

        final OptionalLong parsedAmount = this.parseAmount(amount);
        final long balance = this.getLongBalance(accountID, economyType);
        if (parsedAmount.isEmpty())
            return this.failure(amount, balance, "Amount must be a non-negative whole number within long range.");

        if (parsedAmount.getAsLong() > balance)
            return this.failure(amount, balance, "Insufficient funds.");

        return this.success(amount, balance);
    }

    private @NotNull EconomyResponse withdraw(
            @NotNull UUID accountID,
            @NotNull PREconomyType economyType,
            @NotNull BigDecimal amount
    ) {
        final EconomyResponse validation = this.canWithdraw(accountID, economyType, amount);
        if (!validation.transactionSuccess())
            return validation;

        final long value = this.parseAmount(amount).orElseThrow();
        if (value == 0L)
            return validation;

        try {
            final boolean success = economyType.withdraw(accountID, VAULT_CONTEXT, value).join();
            if (!success)
                return this.failure(amount, this.getLongBalance(accountID, economyType), "Withdrawal failed.");

            final long balance = Math.subtractExact(validation.balance.longValueExact(), value);
            return this.success(amount, balance);
        } catch (RuntimeException exception) {
            return this.failure(amount, this.getLongBalance(accountID, economyType), "Withdrawal failed: " + exception.getMessage());
        }
    }

    private @NotNull EconomyResponse canDeposit(
            @NotNull UUID accountID,
            @NotNull PREconomyType economyType,
            @NotNull BigDecimal amount
    ) {
        if (!this.hasAccount(accountID))
            return this.failure(amount, 0L, "Account not found.");

        final OptionalLong parsedAmount = this.parseAmount(amount);
        final long balance = this.getLongBalance(accountID, economyType);
        if (parsedAmount.isEmpty())
            return this.failure(amount, balance, "Amount must be a non-negative whole number within long range.");

        final long value = parsedAmount.getAsLong();
        if (value > Long.MAX_VALUE - balance)
            return this.failure(amount, balance, "Balance would exceed the maximum supported value.");

        return this.success(amount, balance);
    }

    private @NotNull EconomyResponse deposit(
            @NotNull UUID accountID,
            @NotNull PREconomyType economyType,
            @NotNull BigDecimal amount
    ) {
        final EconomyResponse validation = this.canDeposit(accountID, economyType, amount);
        if (!validation.transactionSuccess())
            return validation;

        final long value = this.parseAmount(amount).orElseThrow();
        if (value == 0L)
            return validation;

        try {
            final boolean success = economyType.deposit(accountID, VAULT_CONTEXT, value).join();
            if (!success)
                return this.failure(amount, this.getLongBalance(accountID, economyType), "Deposit failed.");

            final long balance = Math.addExact(validation.balance.longValueExact(), value);
            return this.success(amount, balance);
        } catch (RuntimeException exception) {
            return this.failure(amount, this.getLongBalance(accountID, economyType), "Deposit failed: " + exception.getMessage());
        }
    }

    private boolean hasAmount(
            @NotNull UUID accountID,
            @NotNull PREconomyType economyType,
            @NotNull BigDecimal amount
    ) {
        if (!this.hasAccount(accountID))
            return false;

        final OptionalLong parsedAmount = this.parseAmount(amount);
        if (parsedAmount.isEmpty())
            return false;

        return this.getLongBalance(accountID, economyType) >= parsedAmount.getAsLong();
    }

    private @NotNull BigDecimal getBalance(
            @NotNull UUID accountID,
            @NotNull PREconomyType economyType
    ) {
        if (!this.hasAccount(accountID))
            return BigDecimal.ZERO;

        return BigDecimal.valueOf(this.getLongBalance(accountID, economyType));
    }

    private long getLongBalance(
            @NotNull UUID accountID,
            @NotNull PREconomyType economyType
    ) {
        return Math.max(0L, economyType.getBalance(accountID));
    }

    private boolean renameExistingAccount(
            @NotNull UUID accountID,
            @NotNull String name
    ) {
        final PRPlayer player = this.playerManager.get(accountID, false);
        if (player == null)
            return false;

        this.playerManager.setPlayerName(player, name);
        return true;
    }

    private @NotNull OptionalLong parseAmount(@NotNull BigDecimal amount) {
        if (amount.signum() < 0)
            return OptionalLong.empty();

        try {
            return OptionalLong.of(amount.longValueExact());
        } catch (ArithmeticException exception) {
            return OptionalLong.empty();
        }
    }

    private @NotNull EconomyResponse success(
            @NotNull BigDecimal amount,
            long balance
    ) {
        return new EconomyResponse(
                amount,
                BigDecimal.valueOf(balance),
                ResponseType.SUCCESS,
                ""
        );
    }

    private @NotNull EconomyResponse failure(
            @NotNull BigDecimal amount,
            long balance,
            @NotNull String message
    ) {
        return new EconomyResponse(
                amount,
                BigDecimal.valueOf(balance),
                ResponseType.FAILURE,
                message
        );
    }

    private @NotNull String formatCurrency(
            @NotNull BigDecimal amount,
            @NotNull String currency
    ) {
        final PREconomyType economyType = this.getCurrency(currency);
        if (economyType == null)
            return amount.stripTrailingZeros().toPlainString();

        return this.formatAmount(amount, economyType);
    }

    private @NotNull String formatAmount(
            @NotNull BigDecimal amount,
            @NotNull PREconomyType economyType
    ) {
        final String number = amount.stripTrailingZeros().toPlainString();
        final boolean plural = amount.compareTo(BigDecimal.ONE) != 0;
        return number + " " + this.getCurrencyName(economyType, plural);
    }

    private @NotNull String getCurrencyName(
            @NotNull PREconomyType economyType,
            boolean plural
    ) {
        return switch (economyType) {
            case MONEY -> "Money";
            case STARS -> plural ? "Stars" : "Star";
        };
    }

    private @Nullable PREconomyType getCurrency(@NotNull String currency) {
        return CURRENCIES.get(currency.toLowerCase(Locale.ROOT));
    }

    private static @NotNull String getCurrencyId(@NotNull PREconomyType economyType) {
        return economyType.name().toLowerCase(Locale.ROOT);
    }
}
