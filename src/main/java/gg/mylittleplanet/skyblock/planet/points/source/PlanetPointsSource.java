package gg.mylittleplanet.skyblock.planet.points.source;

import gg.mylittleplanet.protocol.DebugSourceImpl;
import gg.mylittleplanet.skyblock.message_queue.RemoteEventBus;
import gg.mylittleplanet.skyblock.planet.PlanetInstance;
import gg.mylittleplanet.skyblock.planet.data.PlanetData;
import gg.mylittleplanet.skyblock.planet.remote.event.skills.RemotePlanetSkillLevelUpEvent;
import gg.mylittleplanet.skyblock.planet.skills.PlanetSkillType;
import gg.mylittleplanet.skyblock.planet.skills.event.PlanetSkillLevelUpEvent;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.ToString;
import org.jetbrains.annotations.NotNull;

import static gg.mylittleplanet.skyblock.MLPSkyblock.DEBUG_LOGGER;
import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;
import static gg.mylittleplanet.skyblock.planet.points.PlanetPointsUtils.notifyMembersAboutLevelUp;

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
                notifyMembersAboutLevelUp(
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

                final RemotePlanetSkillLevelUpEvent remoteEvent = new RemotePlanetSkillLevelUpEvent(
                        data.getPlanetId(),
                        skillType,
                        subtype,
                        newLevel
                );

                final RemoteEventBus eventBus = INSTANCE.getRemoteEventBus();
                eventBus.post(remoteEvent);
            }
        }
    }
}