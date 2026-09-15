package com.planetrealms.skyblock.planet.points.source;

import com.planetrealms.commons.utils.ColorUtils;
import com.planetrealms.protocol.logging.DebugSourceImpl;
import com.planetrealms.skyblock.config.PRMessages;
import com.planetrealms.skyblock.planet.PlanetInstance;
import com.planetrealms.skyblock.planet.data.PlanetData;
import com.planetrealms.skyblock.planet.skills.PlanetSkillType;
import com.planetrealms.skyblock.planet.skills.event.PlanetSkillLevelUpEvent;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.ToString;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import com.planetrealms.text.WordUtils;
import org.jetbrains.annotations.NotNull;

import java.util.Map;
import java.util.Set;
import java.util.UUID;

import static com.planetrealms.skyblock.PRSkyblock.DEBUG_LOGGER;
import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;
import static com.planetrealms.skyblock.planet.PlanetUtils.addDeferredMessageToOfflineMembers;
import static com.planetrealms.skyblock.planet.PlanetUtils.notifyAllOnlineMembers;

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
                        DebugSourceImpl.PLANET_POINTS,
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
        final Component message = ColorUtils.color(PRMessages.PLANET_SKILL_LEVEL_UP.get(),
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
                null,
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