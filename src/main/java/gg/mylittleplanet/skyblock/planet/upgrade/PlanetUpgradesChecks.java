package gg.mylittleplanet.skyblock.planet.upgrade;

import gg.mylittleplanet.skyblock.actions.CustomActionManager;
import gg.mylittleplanet.skyblock.actions.context.RemotePlanetActionContext;
import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetData;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.requirement.ActionRequirement;
import gg.mylittleplanet.skyblock.requirement.planet.RemotePlanetRequirementContext;
import lombok.experimental.UtilityClass;
import org.jetbrains.annotations.NotNull;

import java.util.HashMap;
import java.util.List;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

// FIXME add current status of requirements (10/100 Cows killed, etc)
@UtilityClass
public class PlanetUpgradesChecks {

    /**
     * Handles the requirements for upgrading the size of a planet.
     * If any requirement is not met, it runs the corresponding actions.
     *
     * @param player      the player who is trying to upgrade the planet size
     * @param planetData  the remote planet data
     * @return true if any requirement was not met, false otherwise
     */
    public static boolean handleFailedRequirements(@NotNull MLPPlayer player, @NotNull List<@NotNull ActionRequirement> requirements, @NotNull RemotePlanetData planetData) {
        final CustomActionManager actionManager = INSTANCE.getCustomActionManager();

        // check requirements
        boolean anyNotMet = false;

        final RemotePlanetRequirementContext requirementContext = new RemotePlanetRequirementContext(player, planetData);
        for (final ActionRequirement requirement : requirements) {
            if (!requirement.isMet(requirementContext)) {
                anyNotMet = true;
                actionManager.runAction(
                        new RemotePlanetActionContext(player, planetData),
                        requirement.getNotMetActions(),
                        new HashMap<>()
                );
            }
        }
        return anyNotMet;
    }
}
