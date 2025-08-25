package gg.mylittleplanet.skyblock.leaderboard.impl;

import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.skyblock.economy.MLPEconomyType;
import gg.mylittleplanet.skyblock.leaderboard.AbstractLeaderboard;
import gg.mylittleplanet.skyblock.leaderboard.LeaderboardEntry;
import gg.mylittleplanet.skyblock.leaderboard.LeaderboardType;
import gg.mylittleplanet.skyblock.leaderboard.config.LeaderboardConfig;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.toolkit.utils.ColorUtils;
import gg.mylittleplanet.toolkit.utils.ComponentUtils;
import lombok.RequiredArgsConstructor;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.apache.commons.lang.WordUtils;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

@RequiredArgsConstructor
public class PlayerCurrencyLeaderboard extends AbstractLeaderboard {

    private final @NotNull MLPEconomyType economyType;

    @Override
    public @NotNull List<@NotNull LeaderboardEntry> loadAction() {
        final List<LeaderboardEntry> entries = new ArrayList<>();
        for (MLPPlayer player : MLPSkyblock.INSTANCE.getPlayerManager().getPlayerLeaderboard(this.economyType)) {
            final LeaderboardEntry entry = LeaderboardEntry.fromPlayer(player, this.economyType);
            entries.add(entry);
        }

        return entries;
    }

    @Override
    public @Nullable LeaderboardEntry getEntry(@NotNull Player player) {
        final MLPPlayer mlpPlayer = MLPSkyblock.INSTANCE.getPlayerManager().get(player.getUniqueId());
        if (mlpPlayer == null) return null;

        return LeaderboardEntry.fromPlayer(mlpPlayer, this.economyType);
    }

    @Override
    public @NotNull List<@NotNull Component> getHologramHeader() {
        return ColorUtils.color(LeaderboardConfig.Player.HOLOGRAM_HEADER.getValue(),
                Placeholder.parsed("currency", WordUtils.capitalizeFully(this.economyType.name())));
    }

    @Override
    public @NotNull String getHologramEntry(@NotNull LeaderboardEntry entry, int place) {
        return getFormattedText(LeaderboardConfig.Player.HOLOGRAM_ENTRY.getValue()
                .replace("<place>", place + "")
                .replace("<entry>", entry.name())
                .replace("<points>", entry.value() + ""));
    }

    @Override
    public @NotNull String getNoHologramEntry(int place) {
        return getFormattedText(LeaderboardConfig.Player.HOLOGRAM_NO_ENTRY.getValue()
                .replace("<place>", place + ""));
    }

    private static @NotNull String getFormattedText(@NotNull String text) {
        return ComponentUtils.toColoredLegacy(ColorUtils.color(text));
    }

    public static @NotNull LeaderboardType getLeaderboardFromCurrency(@NotNull MLPEconomyType economyType) {
        return switch (economyType) {
            case MONEY -> LeaderboardType.PLAYER_MONEY;
            case EXP -> LeaderboardType.PLAYER_EXP;
            case STARS -> LeaderboardType.PLAYER_STARS;
        };
    }
}
