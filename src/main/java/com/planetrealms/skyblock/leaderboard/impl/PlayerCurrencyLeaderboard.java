package com.planetrealms.skyblock.leaderboard.impl;

import com.planetrealms.commons.utils.ColorUtils;
import com.planetrealms.skyblock.economy.PREconomyType;
import com.planetrealms.skyblock.leaderboard.AbstractLeaderboard;
import com.planetrealms.skyblock.leaderboard.LeaderboardType;
import com.planetrealms.skyblock.leaderboard.config.LeaderboardConfig;
import com.planetrealms.skyblock.leaderboard.entry.LeaderboardEntry;
import com.planetrealms.skyblock.player.PRPlayer;
import com.planetrealms.skyblock.player.PRPlayerManager;
import lombok.RequiredArgsConstructor;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import com.planetrealms.text.WordUtils;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@RequiredArgsConstructor
public class PlayerCurrencyLeaderboard extends AbstractLeaderboard {
    private final PRPlayerManager playerManager = INSTANCE.getPlayerManager();
    private final @NotNull PREconomyType economyType;

    @Override
    public @NotNull String getLeaderboardName() {
        return "PLAYER_" + this.economyType.name();
    }

    @Override
    public void loadAction() {
        for (PRPlayer player : this.playerManager.getPlayerLeaderboard()) {
            final LeaderboardEntry entry = LeaderboardEntry.forPlayerEconomy(player, this.economyType);
            this.addEntry(entry);
        }
    }

    @Override
    public @Nullable LeaderboardEntry getEntry(@NotNull Player player) {
        final PRPlayer prPlayer = this.playerManager.getFromCache(player.getUniqueId());
        if (prPlayer == null) return null;

        return LeaderboardEntry.forPlayerEconomy(prPlayer, this.economyType);
    }

    @Override
    public @NotNull List<@NotNull Component> getHologramHeader() {
        return ColorUtils.color(
                LeaderboardConfig.Player.HOLOGRAM_HEADER.get(),
                Placeholder.parsed("currency", WordUtils.capitalizeFully(this.economyType.name()))
        );
    }

    @Override
    public @NotNull String getHologramEntry(@NotNull LeaderboardEntry entry, int place) {
        return this.getHologramEntry(entry, place, LeaderboardConfig.Player.HOLOGRAM_ENTRY.get());
    }

    @Override
    public @NotNull String getHologramEntry(@NotNull LeaderboardEntry entry, int place, @Nullable String format) {
        return ColorUtils.toColoredLegacy(
                (format == null ? LeaderboardConfig.Player.HOLOGRAM_ENTRY.get() : format)
                        .replace("<place>", place + "")
                        .replace("<entry>", this.playerManager.getPlayerNameByIdSafe(entry.getUniqueId()))
                        .replace("<points>", (int) entry.getValue() + "")
        );
    }

    @Override
    public @NotNull String getNoHologramEntry(int place) {
        return ColorUtils.toColoredLegacy(
                LeaderboardConfig.Player.HOLOGRAM_NO_ENTRY.get()
                        .replace("<place>", place + "")
        );
    }

    public static @NotNull LeaderboardType getLeaderboardFromCurrency(@NotNull PREconomyType economyType) {
        return switch (economyType) {
            case MONEY -> LeaderboardType.PLAYER_MONEY;
        };
    }
}
