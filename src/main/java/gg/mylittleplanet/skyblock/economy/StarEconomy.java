package gg.mylittleplanet.skyblock.economy;

import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import net.milkbowl.vault.economy.AbstractEconomy;
import net.milkbowl.vault.economy.EconomyResponse;
import net.milkbowl.vault.economy.EconomyResponse.ResponseType;

import java.util.List;

// FIXME convert to VaultUnlocked
public class StarEconomy extends AbstractEconomy {

    @Override
    public boolean isEnabled() {
        return true;
    }

    @Override
    public String getName() {
        return "mlp_star_economy";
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
    public String format(double v) {
        return String.valueOf(v);
    }

    @Override
    public String currencyNamePlural() {
        return "Stars";
    }

    @Override
    public String currencyNameSingular() {
        return "Star";
    }

    @Override
    public boolean hasAccount(String s) {
        final MLPPlayerManager playerManager = MLPSkyblock.INSTANCE.getPlayerManager();
        return playerManager.getPlayerIdByName(s) != null;
    }

    @Override
    public boolean hasAccount(String s, String s1) {
        return this.hasAccount(s);
    }

    @Override
    public double getBalance(String s) {
        final MLPPlayerManager playerManager = MLPSkyblock.INSTANCE.getPlayerManager();
        final MLPPlayer mlpPlayer = playerManager.getPlayerByName(s);
        return mlpPlayer != null ? mlpPlayer.getStars() : 0;
    }

    @Override
    public double getBalance(String s, String s1) {
        return this.getBalance(s);
    }

    @Override
    public boolean has(String s, double v) {
        final double balance = this.getBalance(s);
        return balance >= v;
    }

    @Override
    public boolean has(String s, String s1, double v) {
        return this.has(s, v);
    }

    @Override
    public EconomyResponse withdrawPlayer(String s, double v) {
        final MLPPlayerManager playerManager = MLPSkyblock.INSTANCE.getPlayerManager();
        final MLPPlayer mlpPlayer = playerManager.getPlayerByName(s);
        return this.withdrawPlayer(mlpPlayer, v);
    }

    @Override
    public EconomyResponse withdrawPlayer(String s, String s1, double v) {
        return this.withdrawPlayer(s, v);
    }

    public EconomyResponse withdrawPlayer(MLPPlayer mlpPlayer, double v) {
        if (mlpPlayer == null)
            return new EconomyResponse(0, 0, ResponseType.FAILURE, "Player not found");

        if (mlpPlayer.getStars() < v)
            return new EconomyResponse(mlpPlayer.getStars(), 0, ResponseType.FAILURE, "Insufficient funds");

        mlpPlayer.setStars(mlpPlayer.getStars() - (int) v);
        return new EconomyResponse(v, mlpPlayer.getStars(), ResponseType.SUCCESS, "Withdrawn successfully");
    }

    @Override
    public EconomyResponse depositPlayer(String s, double v) {
        final MLPPlayerManager playerManager = MLPSkyblock.INSTANCE.getPlayerManager();
        final MLPPlayer mlpPlayer = playerManager.getPlayerByName(s);
        return this.depositPlayer(mlpPlayer, v);
    }

    @Override
    public EconomyResponse depositPlayer(String s, String s1, double v) {
        return this.depositPlayer(s, v);
    }

    public EconomyResponse depositPlayer(MLPPlayer mlpPlayer, double v) {
        if (mlpPlayer == null)
            return new EconomyResponse(0, 0, ResponseType.FAILURE, "Player not found");

        mlpPlayer.setStars(mlpPlayer.getStars() + (int) v);
        return new EconomyResponse(v, mlpPlayer.getStars(), ResponseType.SUCCESS, "Deposited successfully");
    }

    @Override
    public EconomyResponse createBank(String s, String s1) {
        return null;
    }

    @Override
    public EconomyResponse deleteBank(String s) {
        return null;
    }

    @Override
    public EconomyResponse bankBalance(String s) {
        return null;
    }

    @Override
    public EconomyResponse bankHas(String s, double v) {
        return null;
    }

    @Override
    public EconomyResponse bankWithdraw(String s, double v) {
        return null;
    }

    @Override
    public EconomyResponse bankDeposit(String s, double v) {
        return null;
    }

    @Override
    public EconomyResponse isBankOwner(String s, String s1) {
        return null;
    }

    @Override
    public EconomyResponse isBankMember(String s, String s1) {
        return null;
    }

    @Override
    public List<String> getBanks() {
        return List.of();
    }

    @Override
    public boolean createPlayerAccount(String s) {
        final MLPPlayerManager playerManager = MLPSkyblock.INSTANCE.getPlayerManager();
        final MLPPlayer mlpPlayer = playerManager.getPlayerByName(s);
        return mlpPlayer != null;
    }

    @Override
    public boolean createPlayerAccount(String s, String s1) {
        return this.createPlayerAccount(s);
    }
}
