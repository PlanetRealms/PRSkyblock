package com.planetrealms.skyblock.planet.skills.event;

import com.planetrealms.skyblock.planet.PlanetInstance;
import com.planetrealms.skyblock.planet.event.PlanetEvent;
import com.planetrealms.skyblock.planet.skills.PlanetSkillType;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;

/**
 * This event is called when a planet levels up a skill.
 */
@Getter
public class PlanetSkillLevelUpEvent extends PlanetEvent {
    private final @NotNull PlanetSkillType skillType;
    private final @NotNull String subtype;

    public PlanetSkillLevelUpEvent(@NotNull PlanetInstance planetInstance,
                                   @NotNull PlanetSkillType skillType,
                                   @NotNull String subtype) {
        super(planetInstance);
        this.skillType = skillType;
        this.subtype = subtype;
    }
}
