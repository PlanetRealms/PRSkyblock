package gg.mylittleplanet.skyblock.papi;

import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.skyblock.economy.MLPEconomyType;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import me.clip.placeholderapi.expansion.PlaceholderExpansion;
import org.bukkit.OfflinePlayer;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class MLPPlaceholderHook extends PlaceholderExpansion {
    @Override
    public @NotNull String getIdentifier() {
        return "mlp";
    }

    @Override
    public @NotNull String getAuthor() {
        return "Wega";
    }

    @Override
    public @NotNull String getVersion() {
        return "1.0";
    }

    @Override
    public boolean persist() {
        return true;
    }

    @Override
    public @Nullable String onRequest(OfflinePlayer player, @NotNull String params) {
        final MLPPlayerManager playerManager = MLPSkyblock.INSTANCE.getPlayerManager();
        final MLPPlayer mlpPlayer = playerManager.get(player.getUniqueId(), false);
        if (mlpPlayer == null) return "";

        return switch (params) {
            case "stars" -> String.valueOf(mlpPlayer.getCurrency(MLPEconomyType.STARS));
            case "money" -> String.valueOf(mlpPlayer.getCurrency(MLPEconomyType.MONEY));
            case "exp" -> String.valueOf(mlpPlayer.getCurrency(MLPEconomyType.EXP));
            default -> null;
        };
    }
}
