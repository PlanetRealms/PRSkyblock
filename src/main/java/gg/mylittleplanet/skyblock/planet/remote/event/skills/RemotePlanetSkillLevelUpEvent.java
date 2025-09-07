package gg.mylittleplanet.skyblock.planet.remote.event.skills;

import gg.mylittleplanet.skyblock.planet.remote.event.RemotePlanetEvent;
import gg.mylittleplanet.skyblock.planet.skills.SkillType;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

@Getter
public class RemotePlanetSkillLevelUpEvent extends RemotePlanetEvent {

    private final @NotNull SkillType skillType;
    private final @NotNull String subtype;
    private final int newLevel;
    public RemotePlanetSkillLevelUpEvent(@NotNull UUID planetId,
                                         @NotNull SkillType skillType,
                                         @NotNull String subtype,
                                         int newLevel) {
        super(planetId);
        this.skillType = skillType;
        this.subtype = subtype;
        this.newLevel = newLevel;
    }
}
