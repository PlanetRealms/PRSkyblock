package gg.mylittleplanet.skyblock.planet.upgrade;

import gg.mylittleplanet.skyblock.actions.CustomActionManager;
import gg.mylittleplanet.skyblock.actions.context.RemotePlanetActionContext;
import gg.mylittleplanet.skyblock.planet.config.PlanetConfig;
import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetData;
import gg.mylittleplanet.skyblock.planet.upgrade.impl.bank.PlanetBankLimitUpgrade;
import gg.mylittleplanet.skyblock.planet.upgrade.impl.bank.PlanetBankLimitUpgradeConfig;
import gg.mylittleplanet.skyblock.planet.upgrade.impl.crops.PlanetCropsGrowthSpeedUpgrade;
import gg.mylittleplanet.skyblock.planet.upgrade.impl.crops.PlanetCropsGrowthSpeedUpgradeConfig;
import gg.mylittleplanet.skyblock.planet.upgrade.impl.generator.PlanetGeneratorCooldownReductionUpgrade;
import gg.mylittleplanet.skyblock.planet.upgrade.impl.generator.PlanetGeneratorCooldownReductionUpgradeConfig;
import gg.mylittleplanet.skyblock.planet.upgrade.impl.member.PlanetMemberLimitUpgrade;
import gg.mylittleplanet.skyblock.planet.upgrade.impl.member.PlanetMemberLimitUpgradeConfig;
import gg.mylittleplanet.skyblock.planet.upgrade.impl.size.PlanetSizeUpgrade;
import gg.mylittleplanet.skyblock.planet.upgrade.impl.size.PlanetSizeUpgradeConfig;
import gg.mylittleplanet.skyblock.planet.upgrade.impl.spawner.PlanetSpawnerTimeReductionUpgrade;
import gg.mylittleplanet.skyblock.planet.upgrade.impl.spawner.PlanetSpawnerTimeReductionUpgradeConfig;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import lombok.experimental.UtilityClass;
import org.bukkit.Bukkit;
import org.jetbrains.annotations.NotNull;

import java.util.*;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@UtilityClass
public class PlanetUpgradesActions {

    public static void runInitiatorActionsAfterUpgradeSize(@NotNull MLPPlayer player, @NotNull RemotePlanetData planetData) {
        final int nextUpgrade = planetData.getSizeUpgrade() + 1;
        final PlanetConfig config = planetData.getPlanetConfig();
        final PlanetSizeUpgradeConfig upgradeConfig = config.upgrades().sizeUpgrades();
        final PlanetSizeUpgrade upgrade = upgradeConfig.get(nextUpgrade);

        runInitiatorActions(
                player,
                upgrade.actionsForInitiator(),
                planetData
        );
    }

    public static void runInitiatorActionsAfterMemberLimitUpgrade(@NotNull MLPPlayer player,
                                                                  @NotNull RemotePlanetData planetData) {
        final int nextUpgrade = planetData.getSizeUpgrade() + 1;
        final PlanetConfig config = planetData.getPlanetConfig();
        final PlanetMemberLimitUpgradeConfig upgradeConfig = config.upgrades().memberLimitUpgrades();
        final PlanetMemberLimitUpgrade upgrade = upgradeConfig.get(nextUpgrade);

        runInitiatorActions(
                player,
                upgrade.actionsForInitiator(),
                planetData
        );
    }

    public static void runInitiatorActionsAfterBankLimitUpgrade(@NotNull MLPPlayer player,
                                                                @NotNull RemotePlanetData planetData) {
        final int nextUpgrade = planetData.getBankLimitUpgrade() + 1;
        final PlanetConfig config = planetData.getPlanetConfig();
        final PlanetBankLimitUpgradeConfig upgradeConfig = config.upgrades().bankLimitUpgrades();
        final PlanetBankLimitUpgrade upgrade = upgradeConfig.get(nextUpgrade);

        runInitiatorActions(
                player,
                upgrade.actionsForInitiator(),
                planetData
        );
    }

    public static void runInitiatorActionsAfterCropsGrowthSpeedUpgrade(@NotNull MLPPlayer player,
                                                                       @NotNull RemotePlanetData planetData) {
        final int nextUpgrade = planetData.getCropsGrowthSpeedUpgrade() + 1;
        final PlanetConfig config = planetData.getPlanetConfig();
        final PlanetCropsGrowthSpeedUpgradeConfig upgradeConfig = config.upgrades().cropsGrowthSpeedUpgrades();
        final PlanetCropsGrowthSpeedUpgrade upgrade = upgradeConfig.get(nextUpgrade);

        runInitiatorActions(
                player,
                upgrade.actionsForInitiator(),
                planetData
        );
    }

    public static void runInitiatorActionsAfterGeneratorCooldownReductionUpgrade(@NotNull MLPPlayer player,
                                                                                 @NotNull RemotePlanetData planetData) {
        final int nextUpgrade = planetData.getGeneratorCooldownReductionUpgrade() + 1;
        final PlanetConfig config = planetData.getPlanetConfig();
        final PlanetGeneratorCooldownReductionUpgradeConfig upgradeConfig = config.upgrades().generatorCooldownReductionUpgrades();
        final PlanetGeneratorCooldownReductionUpgrade upgrade = upgradeConfig.get(nextUpgrade);

        runInitiatorActions(
                player,
                upgrade.actionsForInitiator(),
                planetData
        );
    }

    public static void runInitiatorActionsAfterSpawnerTimeReductionUpgrade(@NotNull MLPPlayer player,
                                                                           @NotNull RemotePlanetData planetData) {
        final int nextUpgrade = planetData.getSpawnerTimerReductionUpgrade() + 1;
        final PlanetConfig config = planetData.getPlanetConfig();
        final PlanetSpawnerTimeReductionUpgradeConfig upgradeConfig = config.upgrades().spawnerTimeReductionUpgrades();
        final PlanetSpawnerTimeReductionUpgrade upgrade = upgradeConfig.get(nextUpgrade);

        runInitiatorActions(
                player,
                upgrade.actionsForInitiator(),
                planetData
        );
    }

    private static void runInitiatorActions(@NotNull MLPPlayer player,
                                            @NotNull List<@NotNull String> actionsForInitiator,
                                            @NotNull RemotePlanetData planetData) {
        final CustomActionManager actionManager = INSTANCE.getCustomActionManager();
        actionManager.runAction(
                new RemotePlanetActionContext(player, planetData),
                actionsForInitiator,
                new HashMap<>()
        );
    }

    public static void runMemberActionsAfterUpgradeSize(@NotNull UUID playerId,
                                                        @NotNull RemotePlanetData planetData) {
        final int nextUpgrade = planetData.getSizeUpgrade() + 1;
        final PlanetConfig config = planetData.getPlanetConfig();
        final PlanetSizeUpgradeConfig upgradeConfig = config.upgrades().sizeUpgrades();
        final PlanetSizeUpgrade upgrade = upgradeConfig.get(nextUpgrade);

        runMemberActions(
                playerId,
                upgrade.actionsForMembers(),
                planetData
        );
    }

    public static void runMemberActionsAfterMemberLimitUpgrade(@NotNull UUID playerId,
                                                               @NotNull RemotePlanetData planetData) {
        final int nextUpgrade = planetData.getMemberLimitUpgrade() + 1;
        final PlanetConfig config = planetData.getPlanetConfig();
        final PlanetMemberLimitUpgradeConfig upgradeConfig = config.upgrades().memberLimitUpgrades();
        final PlanetMemberLimitUpgrade upgrade = upgradeConfig.get(nextUpgrade);

        runMemberActions(
                playerId,
                upgrade.actionsForMembers(),
                planetData
        );
    }

    public static void runMemberActionsAfterBankLimitUpgrade(@NotNull UUID playerId,
                                                             @NotNull RemotePlanetData planetData) {
        final int nextUpgrade = planetData.getBankLimitUpgrade() + 1;
        final PlanetConfig config = planetData.getPlanetConfig();
        final PlanetBankLimitUpgradeConfig upgradeConfig = config.upgrades().bankLimitUpgrades();
        final PlanetBankLimitUpgrade upgrade = upgradeConfig.get(nextUpgrade);

        runMemberActions(
                playerId,
                upgrade.actionsForMembers(),
                planetData
        );
    }

    public static void runMemberActionsAfterCropsGrowthSpeedUpgrade(@NotNull UUID playerId,
                                                                    @NotNull RemotePlanetData planetData) {
        final int nextUpgrade = planetData.getCropsGrowthSpeedUpgrade() + 1;
        final PlanetConfig config = planetData.getPlanetConfig();
        final PlanetCropsGrowthSpeedUpgradeConfig upgradeConfig = config.upgrades().cropsGrowthSpeedUpgrades();
        final PlanetCropsGrowthSpeedUpgrade upgrade = upgradeConfig.get(nextUpgrade);

        runMemberActions(
                playerId,
                upgrade.actionsForMembers(),
                planetData
        );
    }

    public static void runMemberActionsAfterGeneratorCooldownReductionUpgrade(@NotNull UUID playerId,
                                                                              @NotNull RemotePlanetData planetData) {
        final int nextUpgrade = planetData.getGeneratorCooldownReductionUpgrade() + 1;
        final PlanetConfig config = planetData.getPlanetConfig();
        final PlanetGeneratorCooldownReductionUpgradeConfig upgradeConfig = config.upgrades().generatorCooldownReductionUpgrades();
        final PlanetGeneratorCooldownReductionUpgrade upgrade = upgradeConfig.get(nextUpgrade);

        runMemberActions(
                playerId,
                upgrade.actionsForMembers(),
                planetData
        );
    }

    public static void runMemberActionsAfterSpawnerTimeReductionUpgrade(@NotNull UUID playerId,
                                                                        @NotNull RemotePlanetData planetData) {
        final int nextUpgrade = planetData.getSpawnerTimerReductionUpgrade() + 1;
        final PlanetConfig config = planetData.getPlanetConfig();
        final PlanetSpawnerTimeReductionUpgradeConfig upgradeConfig = config.upgrades().spawnerTimeReductionUpgrades();
        final PlanetSpawnerTimeReductionUpgrade upgrade = upgradeConfig.get(nextUpgrade);

        runMemberActions(
                playerId,
                upgrade.actionsForMembers(),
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
