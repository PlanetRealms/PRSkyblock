package gg.mylittleplanet.skyblock.planet.upgrade;

import gg.mylittleplanet.commons.utils.ColorUtils;
import gg.mylittleplanet.skyblock.actions.CustomActionManager;
import gg.mylittleplanet.skyblock.actions.context.RemotePlanetActionContext;
import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetData;
import gg.mylittleplanet.skyblock.planet.upgrade.impl.bank.PlanetBankLimitUpgrade;
import gg.mylittleplanet.skyblock.planet.upgrade.impl.crops.PlanetCropsGrowthUpgrade;
import gg.mylittleplanet.skyblock.planet.upgrade.impl.fishing.PlanetFishingTimeUpgrade;
import gg.mylittleplanet.skyblock.planet.upgrade.impl.generator.PlanetGeneratorCooldownUpgrade;
import gg.mylittleplanet.skyblock.planet.upgrade.impl.level.PlanetLevelRequirement;
import gg.mylittleplanet.skyblock.planet.upgrade.impl.member.PlanetMemberLimitUpgrade;
import gg.mylittleplanet.skyblock.planet.upgrade.impl.level.PlanetLevelUpgrade;
import gg.mylittleplanet.skyblock.planet.upgrade.impl.spawner.amount.PlanetSpawnerAmountUpgrade;
import gg.mylittleplanet.skyblock.planet.upgrade.impl.spawner.time.PlanetSpawnerTimeUpgrade;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import lombok.experimental.UtilityClass;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.Bukkit;
import org.jetbrains.annotations.NotNull;

import java.util.*;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;
import static gg.mylittleplanet.skyblock.planet.cmd.PlanetCmdUtils.notifyAllOnlineMembers;

@UtilityClass
public class PlanetUpgradesActions {

    public static void notifyMembersAboutPlanetLevelThreshold(
            @NotNull Set<@NotNull UUID> members,
            @NotNull PlanetLevelRequirement requirement,
            float threshold
    ) {
        final Component msg = ColorUtils.color(
                requirement.thresholdMessage(),
                Placeholder.parsed("threshold", (int) threshold + "")
        );
        final String sound = "planet-level-threshold-reached";

        notifyAllOnlineMembers(
                members,
                null,
                msg,
                INSTANCE.getSounds().get(sound)
        );
    }

    public static void runInitiatorActionsAfterUpgrade(@NotNull MLPPlayer player,
                                                       @NotNull RemotePlanetData planetData,
                                                       @NotNull PlanetUpgrade planetUpgrade) {
        final PlanetUpgrades planetUpgrades = planetData.getUpgrades();
        final Object upgradeInstance = planetUpgrades.getCurrentUpgradeInstance(planetUpgrade);

        final List<@NotNull String> actionsForInitiator = switch (planetUpgrade) {
            case LEVEL -> ((PlanetLevelUpgrade) upgradeInstance).actionsForInitiator();
            case MEMBER_LIMIT -> ((PlanetMemberLimitUpgrade) upgradeInstance).actionsForInitiator();
            case BANK_LIMIT -> ((PlanetBankLimitUpgrade) upgradeInstance).actionsForInitiator();
            case CROPS_GROWTH_SPEED -> ((PlanetCropsGrowthUpgrade) upgradeInstance).actionsForInitiator();
            case GENERATOR_COOLDOWN -> ((PlanetGeneratorCooldownUpgrade) upgradeInstance).actionsForInitiator();
            case SPAWNER_TIME -> ((PlanetSpawnerTimeUpgrade) upgradeInstance).actionsForInitiator();
            case FISHING_TIME -> ((PlanetFishingTimeUpgrade) upgradeInstance).actionsForInitiator();
            case SPAWNER_AMOUNT -> ((PlanetSpawnerAmountUpgrade) upgradeInstance).actionsForInitiator();
        };

        final CustomActionManager actionManager = INSTANCE.getCustomActionManager();
        actionManager.runAction(
                new RemotePlanetActionContext(player, planetData),
                actionsForInitiator,
                new HashMap<>()
        );
    }

    public static void runMemberActionsAfterUpgrade(@NotNull UUID playerId,
                                                    @NotNull RemotePlanetData planetData,
                                                    @NotNull PlanetUpgrade planetUpgrade) {
        final PlanetUpgrades planetUpgrades = planetData.getUpgrades();
        final Object upgradeInstance = planetUpgrades.getCurrentUpgradeInstance(planetUpgrade);

        final List<@NotNull String> actionsForMember = switch (planetUpgrade) {
            case LEVEL -> ((PlanetLevelUpgrade) upgradeInstance).actionsForMembers();
            case MEMBER_LIMIT -> ((PlanetMemberLimitUpgrade) upgradeInstance).actionsForMembers();
            case BANK_LIMIT -> ((PlanetBankLimitUpgrade) upgradeInstance).actionsForMembers();
            case CROPS_GROWTH_SPEED -> ((PlanetCropsGrowthUpgrade) upgradeInstance).actionsForMembers();
            case GENERATOR_COOLDOWN -> ((PlanetGeneratorCooldownUpgrade) upgradeInstance).actionsForMembers();
            case SPAWNER_TIME -> ((PlanetSpawnerTimeUpgrade) upgradeInstance).actionsForMembers();
            case FISHING_TIME -> ((PlanetFishingTimeUpgrade) upgradeInstance).actionsForMembers();
            case SPAWNER_AMOUNT -> ((PlanetSpawnerAmountUpgrade) upgradeInstance).actionsForMembers();
        };

        runMemberActions(
                playerId,
                actionsForMember,
                planetData
        );
    }

    private static void runMemberActions(@NotNull UUID playerId,
                                         @NotNull List<@NotNull String> actionsForMembers,
                                         @NotNull RemotePlanetData planetData) {
        final CustomActionManager actionManager = INSTANCE.getCustomActionManager();
        final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();

        // the actions for the initiator will be run separately
        planetData.getMembersUUIDs(true).stream()
                .map(Bukkit::getPlayer)
                .filter(Objects::nonNull)
                .filter(member -> !member.getUniqueId().equals(playerId)) // don't run actions for the initiator
                .forEach(member -> {
                    final MLPPlayer mlpMember = INSTANCE.getPlayerManager().getFromCache(member.getUniqueId());
                    actionManager.runAction(
                            new RemotePlanetActionContext(mlpMember, planetData),
                            actionsForMembers,
                            new HashMap<>(Map.of(
                                    "<initiator_name>", playerManager.getPlayerNameByIdSafe(playerId)
                            ))
                    );
                });
    }
}
