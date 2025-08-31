package gg.mylittleplanet.skyblock.planet.skills.event;

import gg.mylittleplanet.skyblock.planet.PlanetInstance;
import gg.mylittleplanet.skyblock.planet.event.PlanetEvent;
import gg.mylittleplanet.skyblock.planet.skills.SkillType;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;

/**
 * This event is called when a new planet is created.
 * It is used to initialize the planet instance and set up its data.
 */
@Getter
public class PlanetSkillLevelUpEvent extends PlanetEvent {
    private final @NotNull SkillType skillType;
    private final @NotNull String subtype;

    public PlanetSkillLevelUpEvent(@NotNull PlanetInstance planetInstance,
                                   @NotNull SkillType skillType,
                                   @NotNull String subtype) {
        super(planetInstance);
        this.skillType = skillType;
        this.subtype = subtype;
    }
}
