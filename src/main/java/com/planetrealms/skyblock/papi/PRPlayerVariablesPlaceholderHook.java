package com.planetrealms.skyblock.papi;

import com.planetrealms.skyblock.player.PRPlayer;
import com.planetrealms.skyblock.player.PRPlayerManager;
import com.planetrealms.skyblock.player.remote.RemotePlayerData;
import com.planetrealms.skyblock.player.variable.PlayerVariablesConfig;
import me.clip.placeholderapi.expansion.PlaceholderExpansion;
import org.bukkit.OfflinePlayer;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Locale;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

/**
 * %prvar_<key>%: a raw persistent player string variable.
 * Never performs database I/O in PlaceholderAPI's synchronous callbacks.
 */
public class PRPlayerVariablesPlaceholderHook extends PlaceholderExpansion {
    @Override
    public @NotNull String getIdentifier() {
        return "prvar";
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
    public @NotNull String onRequest(@Nullable OfflinePlayer player, @NotNull String params) {
        if (player == null || params.isEmpty()) return "";

        final String key = params.toLowerCase(Locale.ROOT);
        if (!PlayerVariablesConfig.isDefined(key)) return null;

        final PRPlayerManager manager = INSTANCE.getPlayerManager();
        final PRPlayer localPlayer = manager.getFromCache(player.getUniqueId());
        if (localPlayer != null) {
            final String value = localPlayer.getPlayerVariable(key);
            return value != null ? value : "";
        }

        final RemotePlayerData remotePlayer = manager.getRemotePlayerData(player.getUniqueId());
        if (remotePlayer == null) return PlayerVariablesConfig.getDefaultValue(key);

        final String value = remotePlayer.getPlayerVariable(key);
        return value != null ? value : PlayerVariablesConfig.getDefaultValue(key);
    }
}
