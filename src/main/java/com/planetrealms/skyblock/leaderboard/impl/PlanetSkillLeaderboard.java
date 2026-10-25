package com.planetrealms.skyblock.leaderboard.impl;

import com.planetrealms.commons.utils.ColorUtils;
import com.planetrealms.skyblock.leaderboard.AbstractLeaderboard;
import com.planetrealms.skyblock.leaderboard.config.LeaderboardConfig;
import com.planetrealms.skyblock.leaderboard.entry.LeaderboardEntry;
import com.planetrealms.skyblock.leaderboard.entry.PlanetLeaderboardEntry;
import com.planetrealms.skyblock.planet.data.PlanetData;
import com.planetrealms.skyblock.planet.remote.RemotePlanetData;
import com.planetrealms.skyblock.planet.remote.RemotePlanetManager;
import com.planetrealms.skyblock.planet.skills.PlanetSkillType;
import com.planetrealms.skyblock.player.PRPlayerManager;
import lombok.RequiredArgsConstructor;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import com.planetrealms.text.WordUtils;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.UUID;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@RequiredArgsConstructor
public class PlanetSkillLeaderboard extends AbstractLeaderboard {
    private final RemotePlanetManager remotePlanetManager = INSTANCE.getRemotePlanetManager();
    private final PRPlayerManager playerManager = INSTANCE.getPlayerManager();
    private final PlanetSkillType skillType;

    @Override
    public @NotNull String getLeaderboardName() {
        return "PLANET_" + this.skillType.name();
    }

    @Override
    public void loadAction() {
        for (PlanetData planetData : INSTANCE.getPlanetDataManager().getPlanetLeaderboard()) {
            final PlanetLeaderboardEntry entry = PlanetLeaderboardEntry.forPlanetPoints(planetData, this.skillType);
            this.addEntry(entry);
        }
    }

    @Override
    public @Nullable LeaderboardEntry getEntry(@NotNull Player player) {
        final UUID planetId = INSTANCE.getPlayerManager().getPlanetIdForPlayer(player.getUniqueId());

        final RemotePlanetData remotePlanetData = this.remotePlanetManager.getPlanetDataByPlanetId(planetId, true);
        if (remotePlanetData == null) return null;

        return PlanetLeaderboardEntry.forPlanetPoints(remotePlanetData, this.skillType);
    }

    @Override
    public @NotNull List<@NotNull Component> getHologramHeader() {
        return ColorUtils.color(
                LeaderboardConfig.PlanetSkill.HOLOGRAM_HEADER.get(),
                Placeholder.parsed("skill", WordUtils.capitalizeFully(this.skillType.name()))
        );
    }

    @Override
    public @NotNull String getHologramEntry(@NotNull LeaderboardEntry entry, int place) {
        return this.getHologramEntry(entry, place, LeaderboardConfig.PlanetSkill.HOLOGRAM_ENTRY.get());
    }

    @Override
    public @NotNull String getHologramEntry(@NotNull LeaderboardEntry entry, int place, @Nullable String format) {
        return ColorUtils.toColoredLegacy(
                (format == null ? LeaderboardConfig.PlanetSkill.HOLOGRAM_ENTRY.get() : format)
                        .replace("<place>", place + "")
                        .replace("<entry>", this.playerManager.getPlayerNameByIdSafe(entry.getUniqueId()))
                        .replace("<points>", (int) entry.getValue() + "")
        );
    }

    @Override
    public @NotNull String getNoHologramEntry(int place) {
        return ColorUtils.toColoredLegacy(
                LeaderboardConfig.PlanetSkill.HOLOGRAM_NO_ENTRY.get()
                        .replace("<place>", place + "")
        );
    }
}
