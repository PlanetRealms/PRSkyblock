package gg.mylittleplanet.skyblock.economy;

import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import net.milkbowl.vault2.economy.AccountPermission;
import net.milkbowl.vault2.economy.Economy;
import net.milkbowl.vault2.economy.EconomyResponse;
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
        return true;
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

    // FIXME continue here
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
        return false;
    }

    @Override
    public boolean accountSupportsCurrency(@NotNull String plugin, @NotNull UUID accountID, @NotNull String currency, @NotNull String world) {
        return false;
    }

    @Override
    public @NotNull BigDecimal getBalance(@NotNull String pluginName, @NotNull UUID accountID) {
        final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();

        if (playerManager.getPlayerNameById(accountID) == null)
            return BigDecimal.ZERO;

        final MLPPlayer player = playerManager.get(accountID);
        final long money = player.getMoney();

        return BigDecimal.valueOf(money);
    }

    @Override
    public @NotNull BigDecimal getBalance(@NotNull String pluginName, @NotNull UUID accountID, @NotNull String world) {
        return this.getBalance(pluginName, accountID);
    }

    @Override
    public @NotNull BigDecimal getBalance(@NotNull String pluginName, @NotNull UUID accountID, @NotNull String world, @NotNull String currency) {
        switch (currency) {
            case "money" -> {
                return this.getBalance(pluginName, accountID, world);
            }
            case "exp" -> {
                final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();
                final MLPPlayer player = playerManager.get(accountID);
                final long exp = player.getExp();
                return BigDecimal.valueOf(exp);
            }
            case "stars" -> {
                final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();
                final MLPPlayer player = playerManager.get(accountID);
                final long stars = player.getStars();
                return BigDecimal.valueOf(stars);
            }
            default -> throw new IllegalArgumentException("Unsupported currency: " + currency);
        }
    }

    @Override
    public boolean has(@NotNull String pluginName, @NotNull UUID accountID, @NotNull BigDecimal amount) {
        final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();
        if (playerManager.getPlayerNameById(accountID) == null)
            return false;

        final MLPPlayer player = playerManager.get(accountID);
        final long money = player.getMoney();
        return money >= amount.longValue();
    }

    @Override
    public boolean has(@NotNull String pluginName, @NotNull UUID accountID, @NotNull String worldName, @NotNull BigDecimal amount) {
        return this.has(pluginName, accountID, amount);
    }

    @Override
    public boolean has(@NotNull String pluginName, @NotNull UUID accountID, @NotNull String worldName, @NotNull String currency, @NotNull BigDecimal amount) {
        switch (currency) {
            case "money" -> {
                return this.has(pluginName, accountID, amount);
            }
            case "exp" -> {
                final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();
                final MLPPlayer player = playerManager.get(accountID);
                final long exp = player.getExp();
                return exp >= amount.longValue();
            }
            case "stars" -> {
                final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();
                final MLPPlayer player = playerManager.get(accountID);
                final long stars = player.getStars();
                return stars >= amount.longValue();
            }
            default -> throw new IllegalArgumentException("Unsupported currency: " + currency);
        }
    }

    @Override
    public @NotNull EconomyResponse withdraw(@NotNull String pluginName, @NotNull UUID accountID, @NotNull BigDecimal amount) {
        final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();
        if (playerManager.getPlayerNameById(accountID) == null)
            return new EconomyResponse(amount, BigDecimal.ZERO, EconomyResponse.ResponseType.FAILURE, "Account does not exist");

        final MLPPlayer player = playerManager.get(accountID);
        final long money = player.getMoney();

        if (money < amount.longValue())
            return new EconomyResponse(amount, BigDecimal.valueOf(money), EconomyResponse.ResponseType.FAILURE, "Insufficient funds");

        player.setMoney(money - amount.longValue());
        return new EconomyResponse(amount, BigDecimal.valueOf(money - amount.longValue()), EconomyResponse.ResponseType.SUCCESS, "Withdrawal successful");
    }

    @Override
    public @NotNull EconomyResponse withdraw(@NotNull String pluginName, @NotNull UUID accountID, @NotNull String worldName, @NotNull BigDecimal amount) {
        return this.withdraw(pluginName, accountID, amount);
    }

    @Override
    public @NotNull EconomyResponse withdraw(@NotNull String pluginName, @NotNull UUID accountID, @NotNull String worldName, @NotNull String currency, @NotNull BigDecimal amount) {
        switch (currency) {
            case "money" -> {
                return this.withdraw(pluginName, accountID, amount);
            }
            case "exp" -> {
                final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();
                final MLPPlayer player = playerManager.get(accountID);
                final long exp = player.getExp();

                if (exp < amount.longValue())
                    return new EconomyResponse(amount, BigDecimal.valueOf(exp), EconomyResponse.ResponseType.FAILURE, "Insufficient experience");

                player.setExp(exp - amount.longValue());
                return new EconomyResponse(amount, BigDecimal.valueOf(exp - amount.longValue()), EconomyResponse.ResponseType.SUCCESS, "Experience withdrawal successful");
            }
            case "stars" -> {
                final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();
                final MLPPlayer player = playerManager.get(accountID);
                final long stars = player.getStars();

                if (stars < amount.longValue())
                    return new EconomyResponse(amount, BigDecimal.valueOf(stars), EconomyResponse.ResponseType.FAILURE, "Insufficient stars");

                player.setStars(stars - amount.longValue());
                return new EconomyResponse(amount, BigDecimal.valueOf(stars - amount.longValue()), EconomyResponse.ResponseType.SUCCESS, "Stars withdrawal successful");
            }
            default -> throw new IllegalArgumentException("Unsupported currency: " + currency);
        }
    }

    @Override
    public @NotNull EconomyResponse deposit(@NotNull String pluginName, @NotNull UUID accountID, @NotNull BigDecimal amount) {
        final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();
        if (playerManager.getPlayerNameById(accountID) == null)
            return new EconomyResponse(amount, BigDecimal.ZERO, EconomyResponse.ResponseType.FAILURE, "Account does not exist");

        final MLPPlayer player = playerManager.get(accountID);
        final long money = player.getMoney();

        player.setMoney(money + amount.longValue());
        return new EconomyResponse(amount, BigDecimal.valueOf(money + amount.longValue()), EconomyResponse.ResponseType.SUCCESS, "Deposit successful");
    }

    @Override
    public @NotNull EconomyResponse deposit(@NotNull String pluginName, @NotNull UUID accountID, @NotNull String worldName, @NotNull BigDecimal amount) {
        return this.deposit(pluginName, accountID, amount);
    }

    @Override
    public @NotNull EconomyResponse deposit(@NotNull String pluginName, @NotNull UUID accountID, @NotNull String worldName, @NotNull String currency, @NotNull BigDecimal amount) {
        switch (currency) {
            case "money" -> {
                return this.deposit(pluginName, accountID, amount);
            }
            case "exp" -> {
                final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();
                final MLPPlayer player = playerManager.get(accountID);
                final long exp = player.getExp();

                player.setExp(exp + amount.longValue());
                return new EconomyResponse(amount, BigDecimal.valueOf(exp + amount.longValue()), EconomyResponse.ResponseType.SUCCESS, "Experience deposit successful");
            }
            case "stars" -> {
                final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();
                final MLPPlayer player = playerManager.get(accountID);
                final long stars = player.getStars();

                player.setStars(stars + amount.longValue());
                return new EconomyResponse(amount, BigDecimal.valueOf(stars + amount.longValue()), EconomyResponse.ResponseType.SUCCESS, "Stars deposit successful");
            }
            default -> throw new IllegalArgumentException("Unsupported currency: " + currency);
        }
    }

    @Override
    public boolean createSharedAccount(@NotNull String pluginName, @NotNull UUID accountID, @NotNull String name, @NotNull UUID owner) {
        return false;
    }

    @Override
    public boolean isAccountOwner(@NotNull String pluginName, @NotNull UUID accountID, @NotNull UUID uuid) {
        return false;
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
