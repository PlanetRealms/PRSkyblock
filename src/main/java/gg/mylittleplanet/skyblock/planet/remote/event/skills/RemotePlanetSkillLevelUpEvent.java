package gg.mylittleplanet.skyblock.planet.remote.event.skills;

import gg.mylittleplanet.skyblock.planet.remote.event.RemotePlanetEvent;
import gg.mylittleplanet.skyblock.planet.skills.PlanetSkillType;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

/**
 * This event is used to notify a skill level up,
 * for notifying members.
 */
@Getter
public class RemotePlanetSkillLevelUpEvent extends RemotePlanetEvent {
    private final @NotNull PlanetSkillType skillType;
    private final @NotNull String subtype;
    private final int newLevel;

    public RemotePlanetSkillLevelUpEvent(@NotNull UUID planetId,
                                         @NotNull PlanetSkillType skillType,
                                         @NotNull String subtype,
                                         int newLevel) {
        super(planetId);
        this.skillType = skillType;
        this.subtype = subtype;
        this.newLevel = newLevel;
    }
}
