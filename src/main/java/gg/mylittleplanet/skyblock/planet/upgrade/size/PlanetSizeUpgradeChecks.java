package gg.mylittleplanet.skyblock.planet.upgrade.size;

import gg.mylittleplanet.skyblock.actions.CustomActionManager;
import gg.mylittleplanet.skyblock.actions.context.RemotePlanetActionContext;
import gg.mylittleplanet.skyblock.planet.config.PlanetConfig;
import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetData;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.requirement.ActionRequirement;
import gg.mylittleplanet.skyblock.requirement.planet.RemotePlanetRequirementContext;
import lombok.experimental.UtilityClass;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.HashMap;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@UtilityClass
public class PlanetSizeUpgradeChecks {

    /**
     * Checks if the maximum size upgrade has been reached for the given planet.
     * If it has, it sends a message and plays a sound to the player.
     *
     * @param player      the player who is trying to upgrade the planet size
     * @param planetData  the remote planet data
     * @return true if the maximum size upgrade has been reached, false otherwise
     */
    public static boolean handleMaxSizeReached(@NotNull Player player, @NotNull RemotePlanetData planetData) {
        final int nextUpgrade = planetData.getSizeUpgrade() + 1;
        final PlanetConfig config = planetData.getPlanetConfig();
        final PlanetSizeUpgradeConfig upgradeConfig = config.upgrades().sizeUpgrades();

        if (nextUpgrade > upgradeConfig.getMaxUpgrade()) {
            // FIXME send msg
            // FIXME send sound
            return true;
        }

        return false;
    }

    /**
     * Handles the requirements for upgrading the size of a planet.
     * If any requirement is not met, it runs the corresponding actions.
     *
     * @param player      the player who is trying to upgrade the planet size
     * @param planetData  the remote planet data
     * @return true if any requirement was not met, false otherwise
     */
    public static boolean handleFailedRequirements(@NotNull MLPPlayer player, @NotNull RemotePlanetData planetData) {
        final int nextUpgrade = planetData.getSizeUpgrade() + 1;
        final PlanetConfig config = planetData.getPlanetConfig();
        final PlanetSizeUpgradeConfig upgradeConfig = config.upgrades().sizeUpgrades();
        final PlanetSizeUpgrade upgrade = upgradeConfig.get(nextUpgrade);

        final CustomActionManager actionManager = INSTANCE.getCustomActionManager();

        // check requirements
        boolean anyNotMet = false;

        final RemotePlanetRequirementContext requirementContext = new RemotePlanetRequirementContext(player, planetData);
        for (final ActionRequirement requirement : upgrade.requirements()) {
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
