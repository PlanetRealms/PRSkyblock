package gg.mylittleplanet.skyblock.planet.points.source;

import gg.mylittleplanet.commons.utils.ColorUtils;
import gg.mylittleplanet.protocol.DebugSourceImpl;
import gg.mylittleplanet.skyblock.config.MLPMessages;
import gg.mylittleplanet.skyblock.planet.PlanetInstance;
import gg.mylittleplanet.skyblock.planet.data.PlanetData;
import gg.mylittleplanet.skyblock.planet.skills.PlanetSkillType;
import gg.mylittleplanet.skyblock.planet.skills.event.PlanetSkillLevelUpEvent;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.ToString;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.apache.commons.lang.WordUtils;
import org.jetbrains.annotations.NotNull;

import java.util.Map;
import java.util.Set;
import java.util.UUID;

import static gg.mylittleplanet.skyblock.MLPSkyblock.DEBUG_LOGGER;
import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;
import static gg.mylittleplanet.skyblock.planet.cmd.PlanetCmdUtils.addDeferredMessageToOfflineMembers;
import static gg.mylittleplanet.skyblock.planet.cmd.PlanetCmdUtils.notifyAllOnlineMembers;

@RequiredArgsConstructor
@Getter
@ToString
public abstract class PlanetPointsSource<T extends PlanetPointsContext> {
    private final @NotNull PlanetPointsSourceType type;

    public abstract double getTotalPoints();
    public abstract void addPoints(@NotNull PlanetData data, @NotNull T context);

    protected void tryLevelUp(@NotNull PlanetData data,
                              int previousLevel,
                              int newLevel,
                              @NotNull PlanetSkillType skillType,
                              @NotNull String subtype) {
        if (newLevel > previousLevel) {
            for (int i = previousLevel + 1; i <= newLevel; i++) {
                this.notifyMembersAboutLevelUp(
                        data.getPlanetId(),
                        data.getMembersUUIDs(true),
                        skillType,
                        subtype,
                        i
                );

                final PlanetInstance instance = INSTANCE.getPlanetManager().get(data.getPlanetId());

                DEBUG_LOGGER.debug(
                        DebugSourceImpl.PLANET_DATA,
                        String.format(
                                "Planet %s skill level up: %s (%s) %d -> %d",
                                data.getPlanetId(),
                                skillType,
                                subtype,
                                previousLevel,
                                newLevel
                        )
                );
                new PlanetSkillLevelUpEvent(instance, skillType, subtype).callEvent();
            }
        }
    }

    private void notifyMembersAboutLevelUp(
            @NotNull UUID planetId,
            @NotNull Set<@NotNull UUID> members,
            @NotNull PlanetSkillType skillType,
            @NotNull String subtype,
            int newLevel
    ) {
        final Component message = ColorUtils.color(MLPMessages.PLANET_SKILL_LEVEL_UP.get(),
                Placeholder.parsed("level", newLevel + ""),
                Placeholder.parsed("skill", WordUtils.capitalizeFully(skillType.name().replace("_", " "))),
                Placeholder.parsed("type", subtype));

        final String soundName = "planet-skill-level-up";
        notifyAllOnlineMembers(
                members,
                null,
                message,
                INSTANCE.getSounds().get(soundName)
        );

        addDeferredMessageToOfflineMembers(
                members,
                message,
                soundName,
                -1,
                "planet_skill_level_up",
                Map.of(
                        "skill", skillType.name(),
                        "subtype", subtype,
                        "level", newLevel + "",
                        "planetId", planetId.toString()
                )
        );
    }
}