package gg.mylittleplanet.skyblock.planet.points.source;

import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.skyblock.config.MLPMessages;
import gg.mylittleplanet.skyblock.planet.PlanetInstance;
import gg.mylittleplanet.skyblock.planet.data.PlanetData;
import gg.mylittleplanet.skyblock.planet.skills.SkillType;
import gg.mylittleplanet.skyblock.planet.skills.event.PlanetSkillLevelUpEvent;
import gg.mylittleplanet.toolkit.config.sound.ConfigSound;
import gg.mylittleplanet.toolkit.utils.ColorUtils;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.apache.commons.lang.WordUtils;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.Set;

@RequiredArgsConstructor
@Getter
public abstract class PlanetPointsSource<T extends PlanetPointsContext> {
    private final @NotNull PlanetPointsSourceType type;

    public abstract int getTotalPoints();
    public abstract void addPoints(@NotNull PlanetData data, @NotNull T context);

    protected void tryLevelUp(@NotNull PlanetData data,
                              int previousLevel,
                              int newLevel,
                              @NotNull SkillType skillType,
                              @NotNull String subtype) {
        if (newLevel > previousLevel) {
            final Set<Player> players = data.getOnlineMembers(true);
            for (int i = previousLevel + 1; i <= newLevel; i++) {
                final ConfigSound sound = MLPSkyblock.INSTANCE.getSounds().get("planet-skill-level-up");
                for (Player player : players) {
                    player.sendMessage(ColorUtils.color(MLPMessages.PLANET_SKILL_LEVEL_UP.getValue(),
                            Placeholder.parsed("level", i + ""),
                            Placeholder.parsed("skill", WordUtils.capitalizeFully(skillType.name().replace("_", " "))),
                            Placeholder.parsed("type", subtype)));
                    sound.play(player);
                }

                final PlanetInstance instance = MLPSkyblock.INSTANCE.getPlanetManager().get(data.getPlanetId());
                new PlanetSkillLevelUpEvent(instance, skillType, subtype).callEvent();
            }
        }
    }
}