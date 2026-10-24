package com.planetrealms.skyblock.test.listeners;

import com.planetrealms.skyblock.PRSkyblock;
import com.planetrealms.skyblock.economy.PREconomyType;
import com.planetrealms.skyblock.player.PRPlayer;
import com.planetrealms.testevents.backend.PlayerSnapshot;
import org.bukkit.Bukkit;
import org.bukkit.attribute.Attribute;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.Nullable;

final class PlayerSnapshotFactory {
    private PlayerSnapshotFactory() {}

    static @Nullable Player findPlayer(String playerName) {
        return Bukkit.getPlayerExact(playerName);
    }

    static @Nullable PRPlayer getData(Player player) {
        return PRSkyblock.INSTANCE.getPlayerManager().getFromCache(player.getUniqueId());
    }

    static @Nullable PlayerSnapshot capture(String playerName) {
        final Player player = findPlayer(playerName);
        if (player == null) return null;

        final PRPlayer data = getData(player);
        if (data == null) return null;

        return new PlayerSnapshot(
                player.getUniqueId(),
                player.getName(),
                PRSkyblock.INSTANCE.getServerId(),
                data.getCurrency(PREconomyType.MONEY),
                data.isPaymentsEnabled(),
                player.getFoodLevel(),
                player.getHealth(),
                player.getAttribute(Attribute.MAX_HEALTH).getValue(),
                player.getAllowFlight(),
                player.getGameMode().name(),
                player.getWorld().getName(),
                player.getOpenInventory().getTopInventory().getType().name(),
                player.getOpenInventory().getTitle()
        );
    }
}
