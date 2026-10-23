package com.planetrealms.skyblock.planet.upgrade;

import com.planetrealms.skyblock.actions.CustomActionManager;
import com.planetrealms.skyblock.actions.context.RemotePlanetActionContext;
import com.planetrealms.skyblock.planet.remote.RemotePlanetData;
import com.planetrealms.skyblock.player.PRPlayer;
import com.planetrealms.skyblock.requirement.ActionRequirement;
import com.planetrealms.skyblock.requirement.planet.RemotePlanetRequirementContext;
import lombok.experimental.UtilityClass;
import org.jetbrains.annotations.NotNull;

import java.util.HashMap;
import java.util.List;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@UtilityClass
public class PlanetUpgradesChecks {

    /**
     * Handles the requirements for upgrading the size of a planet.
     * If any requirement is not met, it runs the corresponding actions.
     *
     * @param player     the player who is trying to upgrade the planet size
     * @param planetData the remote planet data
     * @return true if any requirement was not met, false otherwise
     */
    public static boolean handleFailedRequirements(@NotNull PRPlayer player, @NotNull List<@NotNull ActionRequirement> requirements, @NotNull RemotePlanetData planetData) {
        final CustomActionManager actionManager = INSTANCE.getCustomActionManager();

        // check requirements
        boolean anyNotMet = false;

        final RemotePlanetRequirementContext requirementContext = new RemotePlanetRequirementContext(planetData);
        for (final ActionRequirement requirement : requirements) {
            if (!requirement.isMet(requirementContext)) {
                anyNotMet = true;
                actionManager.runActionAsync(
                        new RemotePlanetActionContext(player, planetData),
                        requirement.getParsedNotMetActions(),
                        new HashMap<>(),
                        false
                );
            }
        }
        return anyNotMet;
    }
}
