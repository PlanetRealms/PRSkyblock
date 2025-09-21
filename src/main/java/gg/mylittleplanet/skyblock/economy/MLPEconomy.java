package gg.mylittleplanet.skyblock.economy;

import gg.mylittleplanet.skyblock.economy.context.EconomyAction;
import gg.mylittleplanet.skyblock.economy.context.EconomyContext;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import net.milkbowl.vault2.economy.AccountPermission;
import net.milkbowl.vault2.economy.Economy;
import net.milkbowl.vault2.economy.EconomyResponse;
import org.apache.commons.lang3.EnumUtils;
import org.jetbrains.annotations.NotNull;

import java.math.BigDecimal;
import java.util.*;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

public class MLPEconomy implements Economy {

    @Override
    public boolean isEnabled() {
        return true;
    }

    @Override
    public @NotNull String getName() {
        return "mlp_economy";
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
        return -1;
    }

    @Override
    public @NotNull String format(@NotNull BigDecimal amount) {
        return String.valueOf(amount.longValue());
    }

    @Override
    public @NotNull String format(@NotNull String pluginName, @NotNull BigDecimal amount) {
        return String.valueOf(amount.longValue());
    }

    @Override
    public @NotNull String format(@NotNull BigDecimal amount, @NotNull String currency) {
        return String.valueOf(amount.longValue());
    }

    @Override
    public @NotNull String format(@NotNull String pluginName, @NotNull BigDecimal amount, @NotNull String currency) {
        return String.valueOf(amount.longValue());
    }

    @Override
    public boolean hasCurrency(@NotNull String currency) {
        return currency.equals("money") || currency.equals("exp") || currency.equals("stars");
    }

    @Override
    public @NotNull String getDefaultCurrency(@NotNull String pluginName) {
        return "money";
    }

    @Override
    public @NotNull String defaultCurrencyNamePlural(@NotNull String pluginName) {
        return "money";
    }

    @Override
    public @NotNull String defaultCurrencyNameSingular(@NotNull String pluginName) {
        return "money";
    }

    @Override
    public @NotNull Collection<String> currencies() {
        return List.of(
                "money",
                "exp",
                "stars"
        );
    }

    @Override
    public boolean createAccount(@NotNull UUID accountID, @NotNull String name) {
        return false;
    }

    @Override
    public boolean createAccount(@NotNull UUID accountID, @NotNull String name, boolean player) {
        return false;
    }

    @Override
    public boolean createAccount(@NotNull UUID accountID, @NotNull String name, @NotNull String worldName) {
        return this.createAccount(accountID, name);
    }

    @Override
    public boolean createAccount(@NotNull UUID accountID, @NotNull String name, @NotNull String worldName, boolean player) {
        return this.createAccount(accountID, name, player);
    }

    @Override
    public @NotNull Map<UUID, String> getUUIDNameMap() {
        final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();
        return playerManager.getAllDatabasePlayers();
    }

    @Override
    public Optional<String> getAccountName(@NotNull UUID accountID) {
        return Optional.empty();
    }

    @Override
    public boolean hasAccount(@NotNull UUID accountID) {
        final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();
        return playerManager.getPlayerNameById(accountID) != null;
    }

    @Override
    public boolean hasAccount(@NotNull UUID accountID, @NotNull String worldName) {
        return this.hasAccount(accountID);
    }

    @Override
    public boolean renameAccount(@NotNull UUID accountID, @NotNull String name) {
        return false;
    }

    @Override
    public boolean renameAccount(@NotNull String plugin, @NotNull UUID accountID, @NotNull String name) {
        return false;
    }

    @Override
    public boolean deleteAccount(@NotNull String plugin, @NotNull UUID accountID) {
        return false;
    }

    @Override
    public boolean accountSupportsCurrency(@NotNull String plugin, @NotNull UUID accountID, @NotNull String currency) {
        if (!EnumUtils.isValidEnum(MLPEconomyType.class, currency))
            throw new IllegalArgumentException("Unsupported currency: " + currency);

        return true;
    }

    @Override
    public boolean accountSupportsCurrency(@NotNull String plugin, @NotNull UUID accountID, @NotNull String currency, @NotNull String world) {
        return this.accountSupportsCurrency(plugin, accountID, currency);
    }

    @Override
    public @NotNull BigDecimal getBalance(@NotNull String pluginName, @NotNull UUID accountID) {
        return BigDecimal.valueOf(MLPEconomyType.MONEY.getBalance(accountID));
    }

    @Override
    public @NotNull BigDecimal getBalance(@NotNull String pluginName, @NotNull UUID accountID, @NotNull String world) {
        return this.getBalance(pluginName, accountID);
    }

    @Override
    public @NotNull BigDecimal getBalance(@NotNull String pluginName, @NotNull UUID accountID, @NotNull String world, @NotNull String currency) {
        if (!EnumUtils.isValidEnum(MLPEconomyType.class, currency))
            throw new IllegalArgumentException("Unsupported currency: " + currency);

        final MLPEconomyType economyType = MLPEconomyType.valueOf(currency);
        return BigDecimal.valueOf(economyType.getBalance(accountID));
    }

    @Override
    public boolean has(@NotNull String pluginName, @NotNull UUID accountID, @NotNull BigDecimal amount) {
        final long balance = MLPEconomyType.MONEY.getBalance(accountID);
        return balance >= amount.longValue();
    }

    @Override
    public boolean has(@NotNull String pluginName, @NotNull UUID accountID, @NotNull String worldName, @NotNull BigDecimal amount) {
        return this.has(pluginName, accountID, amount);
    }

    @Override
    public boolean has(@NotNull String pluginName, @NotNull UUID accountID, @NotNull String worldName, @NotNull String currency, @NotNull BigDecimal amount) {
        if (!EnumUtils.isValidEnum(MLPEconomyType.class, currency))
            throw new IllegalArgumentException("Unsupported currency: " + currency);

        final MLPEconomyType economyType = MLPEconomyType.valueOf(currency);
        final long balance = economyType.getBalance(accountID);
        return balance >= amount.longValue();
    }

    @Override
    public @NotNull EconomyResponse withdraw(@NotNull String pluginName, @NotNull UUID accountID, @NotNull BigDecimal amount) {
        return this.withdraw(pluginName, accountID, "", "MONEY", amount);
    }

    @Override
    public @NotNull EconomyResponse withdraw(@NotNull String pluginName, @NotNull UUID accountID, @NotNull String worldName, @NotNull BigDecimal amount) {
        return this.withdraw(pluginName, accountID, amount);
    }

    @Override
    public @NotNull EconomyResponse withdraw(@NotNull String pluginName, @NotNull UUID accountID, @NotNull String worldName, @NotNull String currency, @NotNull BigDecimal amount) {
        if (!EnumUtils.isValidEnum(MLPEconomyType.class, currency))
            throw new IllegalArgumentException("Unsupported currency: " + currency);

        final MLPEconomyType economyType = MLPEconomyType.valueOf(currency);
        final long balance = economyType.getBalance(accountID);

        if (balance < amount.longValue())
            return new EconomyResponse(
                    amount,
                    BigDecimal.valueOf(balance),
                    EconomyResponse.ResponseType.FAILURE,
                    "Insufficient funds"
            );

        final EconomyContext context = new EconomyContext(EconomyAction.VAULT_CHANGE);
        if (economyType.setBalance(accountID, context, balance - amount.longValue()))
            return new EconomyResponse(
                    amount,
                    BigDecimal.valueOf(balance - amount.longValue()),
                    EconomyResponse.ResponseType.SUCCESS,
                    "Withdrawal successful"
            );
        else return new EconomyResponse(
                amount,
                BigDecimal.ZERO,
                EconomyResponse.ResponseType.FAILURE,
                "Account does not exist"
        );
    }

    @Override
    public @NotNull EconomyResponse deposit(@NotNull String pluginName, @NotNull UUID accountID, @NotNull BigDecimal amount) {
        return this.deposit(pluginName, accountID, "", "MONEY", amount);
    }

    @Override
    public @NotNull EconomyResponse deposit(@NotNull String pluginName, @NotNull UUID accountID, @NotNull String worldName, @NotNull BigDecimal amount) {
        return this.deposit(pluginName, accountID, amount);
    }

    @Override
    public @NotNull EconomyResponse deposit(@NotNull String pluginName, @NotNull UUID accountID, @NotNull String worldName, @NotNull String currency, @NotNull BigDecimal amount) {
        if (!EnumUtils.isValidEnum(MLPEconomyType.class, currency))
            throw new IllegalArgumentException("Unsupported currency: " + currency);

        final MLPEconomyType economyType = MLPEconomyType.valueOf(currency);
        final long balance = economyType.getBalance(accountID);

        final EconomyContext context = new EconomyContext(EconomyAction.VAULT_CHANGE);
        if (economyType.setBalance(accountID, context, balance + amount.longValue()))
            return new EconomyResponse(
                    amount,
                    BigDecimal.valueOf(balance + amount.longValue()),
                    EconomyResponse.ResponseType.SUCCESS,
                    "Deposit successful"
            );
        else return new EconomyResponse(
                amount,
                BigDecimal.ZERO,
                EconomyResponse.ResponseType.FAILURE,
                "Account does not exist"
        );
    }

    @Override
    public boolean createSharedAccount(@NotNull String pluginName, @NotNull UUID accountID, @NotNull String name, @NotNull UUID owner) {
        return false;
    }

    @Override
    public boolean isAccountOwner(@NotNull String pluginName, @NotNull UUID accountID, @NotNull UUID uuid) {
        return accountID.equals(uuid);
    }

    @Override
    public boolean setOwner(@NotNull String pluginName, @NotNull UUID accountID, @NotNull UUID uuid) {
        return false;
    }

    @Override
    public boolean isAccountMember(@NotNull String pluginName, @NotNull UUID accountID, @NotNull UUID uuid) {
        return false;
    }

    @Override
    public boolean addAccountMember(@NotNull String pluginName, @NotNull UUID accountID, @NotNull UUID uuid) {
        return false;
    }

    @Override
    public boolean addAccountMember(@NotNull String pluginName, @NotNull UUID accountID, @NotNull UUID uuid, @NotNull AccountPermission... initialPermissions) {
        return false;
    }

    @Override
    public boolean removeAccountMember(@NotNull String pluginName, @NotNull UUID accountID, @NotNull UUID uuid) {
        return false;
    }

    @Override
    public boolean hasAccountPermission(@NotNull String pluginName, @NotNull UUID accountID, @NotNull UUID uuid, @NotNull AccountPermission permission) {
        return false;
    }

    @Override
    public boolean updateAccountPermission(@NotNull String pluginName, @NotNull UUID accountID, @NotNull UUID uuid, @NotNull AccountPermission permission, boolean value) {
        return false;
    }
}
