package gg.mylittleplanet.skyblock.planet.upgrade;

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
import java.util.List;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@UtilityClass
public class PlanetUpgradesChecks {

    /**
     * Checks if the maximum size upgrade has been reached for the given planet.
     * If it has, it sends a message and plays a sound to the player.
     *
     * @param player      the player who is trying to upgrade the planet size
     * @param planetData  the remote planet data
     * @return true if the maximum size upgrade has been reached, false otherwise
     */
    public static boolean handleMaxSizeReached(@NotNull Player player, @NotNull RemotePlanetData planetData) {
        final PlanetConfig config = planetData.getPlanetConfig();
        final int maxSize = config.upgrades().sizeUpgrades().getMaxUpgrade();

        if (planetData.getSizeUpgrade() >= maxSize) {
            // FIXME send msg
            // FIXME send sound
            return true;
        }

        return false;
    }

    public static boolean handleMaxMemberLimitReached(@NotNull Player player, @NotNull RemotePlanetData planetData) {
        final PlanetConfig config = planetData.getPlanetConfig();
        final int maxMembers = config.upgrades().memberLimitUpgrades().getMaxUpgrade();

        if (planetData.getMemberUUIDs(true).size() >= maxMembers) {
            // FIXME send msg
            // FIXME send sound
            return true;
        }

        return false;
    }

    public static boolean handleMaxBankLimitReached(@NotNull Player player, @NotNull RemotePlanetData planetData) {
        final PlanetConfig config = planetData.getPlanetConfig();
        final int maxBankSize = config.upgrades().bankLimitUpgrades().getMaxUpgrade();

        if (planetData.getBankLimitUpgrade() >= maxBankSize) {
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
