package gg.mylittleplanet.skyblock.papi;

import gg.mylittleplanet.skyblock.MLPSkyblock;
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

        // FIXME add other placeholders
        switch (params) {
            case "stars" -> {
                final MLPPlayer mlpPlayer = playerManager.get(player.getUniqueId(), false);
                return mlpPlayer != null
                        ? String.valueOf(mlpPlayer.getStars())
                        : "-1";
            }
            case "money" -> {
                final MLPPlayer mlpPlayer = playerManager.get(player.getUniqueId(), false);
                return mlpPlayer != null
                        ? String.valueOf(mlpPlayer.getMoney())
                        : "-1";
            }
            case "exp" -> {
                final MLPPlayer mlpPlayer = playerManager.get(player.getUniqueId(), false);
                return mlpPlayer != null
                        ? String.valueOf(mlpPlayer.getExp())
                        : "-1";
            }
        }

        return null;
    }
}
