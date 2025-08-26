package gg.mylittleplanet.skyblock.leaderboard.impl;

import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.skyblock.leaderboard.AbstractLeaderboard;
import gg.mylittleplanet.skyblock.leaderboard.LeaderboardEntry;
import gg.mylittleplanet.skyblock.leaderboard.LeaderboardManager;
import gg.mylittleplanet.skyblock.leaderboard.config.LeaderboardConfig;
import gg.mylittleplanet.skyblock.planet.PlanetManager;
import gg.mylittleplanet.skyblock.planet.data.PlanetData;
import gg.mylittleplanet.skyblock.planet.data.PlanetDataManager;
import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetData;
import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetManager;
import gg.mylittleplanet.skyblock.planet.skills.SkillType;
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
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

@RequiredArgsConstructor
public class PlanetSkillLeaderboard extends AbstractLeaderboard {

    private final PlanetManager planetManager = MLPSkyblock.INSTANCE.getPlanetManager();
    private final RemotePlanetManager remotePlanetManager = MLPSkyblock.INSTANCE.getRemotePlanetManager();
    private final PlanetDataManager planetDataManager = MLPSkyblock.INSTANCE.getPlanetDataManager();

    private final SkillType skillType;

    @Override
    public @NotNull List<@NotNull LeaderboardEntry> loadAction() {
        final List<LeaderboardEntry> entries = new ArrayList<>();
        for (PlanetData planetData : MLPSkyblock.INSTANCE.getPlanetDataManager().getPlanetLeaderboard()) {
            final LeaderboardEntry entry = LeaderboardEntry.fromPlanet(planetData, this.skillType);
            entries.add(entry);
        }

        entries.sort(Comparator.comparingLong(LeaderboardEntry::value));

        return entries;
    }

    @Override
    public @Nullable LeaderboardEntry getEntry(@NotNull Player player) {
        final MLPPlayer mlpPlayer = MLPSkyblock.INSTANCE.getPlayerManager().get(player.getUniqueId());
        if (mlpPlayer == null) return null;

        final UUID planetId = this.planetManager.getPlanetIdForPlayer(mlpPlayer);
        final String targetServer = this.remotePlanetManager.getServerByPlanetId(planetId);

        RemotePlanetData remotePlanetData;
        if (targetServer != null)
            remotePlanetData = this.remotePlanetManager.getPlanetDataByPlanetId(targetServer, planetId);
        else {
            final PlanetData planetData = this.planetDataManager.get(planetId);
            if (planetData != null)
                remotePlanetData = RemotePlanetData.of(planetData);
            else
                remotePlanetData = null;
        }

        if (remotePlanetData == null) return null;

        return LeaderboardEntry.fromPlanet(remotePlanetData, this.skillType);
    }

    @Override
    public @NotNull List<@NotNull Component> getHologramHeader() {
        return ColorUtils.color(LeaderboardConfig.PlanetSkill.HOLOGRAM_HEADER.getValue(),
                Placeholder.parsed("skill", WordUtils.capitalizeFully(this.skillType.name())));
    }

    @Override
    public @NotNull String getHologramEntry(@NotNull LeaderboardEntry entry, int place) {
        return getFormattedText(LeaderboardConfig.PlanetSkill.HOLOGRAM_ENTRY.getValue()
                .replace("<place>", place + "")
                .replace("<entry>", entry.name())
                .replace("<points>", entry.value() + ""));
    }

    @Override
    public @NotNull String getNoHologramEntry(int place) {
        return getFormattedText(LeaderboardConfig.PlanetSkill.HOLOGRAM_NO_ENTRY.getValue()
                .replace("<place>", place + ""));
    }

    private static @NotNull String getFormattedText(@NotNull String text) {
        return ComponentUtils.toColoredLegacy(ColorUtils.color(text));
    }
}
