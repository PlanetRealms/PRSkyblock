package gg.mylittleplanet.skyblock.leaderboard.impl;

import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.skyblock.leaderboard.AbstractLeaderboard;
import gg.mylittleplanet.skyblock.leaderboard.LeaderboardEntry;
import gg.mylittleplanet.skyblock.leaderboard.config.LeaderboardConfig;
import gg.mylittleplanet.skyblock.planet.data.PlanetData;
import gg.mylittleplanet.skyblock.planet.data.PlanetDataManager;
import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetData;
import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetManager;
import gg.mylittleplanet.skyblock.planet.skills.SkillType;
import gg.mylittleplanet.toolkit.utils.ColorUtils;
import lombok.RequiredArgsConstructor;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.apache.commons.lang.WordUtils;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

@RequiredArgsConstructor
public class PlanetSkillLeaderboard extends AbstractLeaderboard {
    private final RemotePlanetManager remotePlanetManager = MLPSkyblock.INSTANCE.getRemotePlanetManager();
    private final PlanetDataManager planetDataManager = MLPSkyblock.INSTANCE.getPlanetDataManager();

    private final SkillType skillType;

    @Override
    public @NotNull List<@NotNull LeaderboardEntry> loadAction() {
        final List<LeaderboardEntry> entries = new ArrayList<>();
        for (PlanetData planetData : MLPSkyblock.INSTANCE.getPlanetDataManager().getPlanetLeaderboard()) {
            System.out.println("PLANET DATA = " + planetData);
            final LeaderboardEntry entry = LeaderboardEntry.forPlanetPoints(planetData, this.skillType);
            entries.add(entry);
        }

        entries.sort(Comparator.comparingLong(LeaderboardEntry::value));

        return entries;
    }

    @Override
    public @Nullable LeaderboardEntry getEntry(@NotNull Player player) {
        final UUID planetId = MLPSkyblock.INSTANCE.getPlayerManager().getPlanetIdForPlayer(player.getUniqueId());
        final String targetServer = this.remotePlanetManager.getServerByPlanetId(planetId);

        RemotePlanetData remotePlanetData;
        if (targetServer != null)
            remotePlanetData = this.remotePlanetManager.getPlanetDataByPlanetId(targetServer, planetId);
        else {
            final PlanetData planetData = this.planetDataManager.get(planetId, false);
            if (planetData != null)
                remotePlanetData = RemotePlanetData.of(planetData);
            else
                remotePlanetData = null;
        }

        if (remotePlanetData == null) return null;

        return LeaderboardEntry.forPlanetPoints(remotePlanetData, this.skillType);
    }

    @Override
    public @NotNull List<@NotNull Component> getHologramHeader() {
        return ColorUtils.color(LeaderboardConfig.PlanetSkill.HOLOGRAM_HEADER.getValue(),
                Placeholder.parsed("skill", WordUtils.capitalizeFully(this.skillType.name())));
    }

    @Override
    public @NotNull String getHologramEntry(@NotNull LeaderboardEntry entry, int place) {
        return ColorUtils.toColoredLegacy(LeaderboardConfig.PlanetSkill.HOLOGRAM_ENTRY.getValue()
                .replace("<place>", place + "")
                .replace("<entry>", entry.name())
                .replace("<points>", entry.value() + ""));
    }

    @Override
    public @NotNull String getNoHologramEntry(int place) {
        return ColorUtils.toColoredLegacy(LeaderboardConfig.PlanetSkill.HOLOGRAM_NO_ENTRY.getValue()
                .replace("<place>", place + ""));
    }
}
