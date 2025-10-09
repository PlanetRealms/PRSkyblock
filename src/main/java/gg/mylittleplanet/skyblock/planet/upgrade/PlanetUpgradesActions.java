package gg.mylittleplanet.skyblock.planet.upgrade;

import gg.mylittleplanet.skyblock.actions.CustomActionManager;
import gg.mylittleplanet.skyblock.actions.context.RemotePlanetActionContext;
import gg.mylittleplanet.skyblock.planet.config.PlanetConfig;
import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetData;
import gg.mylittleplanet.skyblock.planet.upgrade.impl.bank.PlanetBankLimitUpgrade;
import gg.mylittleplanet.skyblock.planet.upgrade.impl.bank.PlanetBankLimitUpgradeConfig;
import gg.mylittleplanet.skyblock.planet.upgrade.impl.crops.PlanetCropsGrowthUpgrade;
import gg.mylittleplanet.skyblock.planet.upgrade.impl.crops.PlanetCropsGrowthUpgradeConfig;
import gg.mylittleplanet.skyblock.planet.upgrade.impl.generator.PlanetGeneratorCooldownUpgrade;
import gg.mylittleplanet.skyblock.planet.upgrade.impl.generator.PlanetGeneratorCooldownUpgradeConfig;
import gg.mylittleplanet.skyblock.planet.upgrade.impl.member.PlanetMemberLimitUpgrade;
import gg.mylittleplanet.skyblock.planet.upgrade.impl.member.PlanetMemberLimitUpgradeConfig;
import gg.mylittleplanet.skyblock.planet.upgrade.impl.size.PlanetSizeUpgrade;
import gg.mylittleplanet.skyblock.planet.upgrade.impl.size.PlanetSizeUpgradeConfig;
import gg.mylittleplanet.skyblock.planet.upgrade.impl.spawner.PlanetSpawnerTimeUpgrade;
import gg.mylittleplanet.skyblock.planet.upgrade.impl.spawner.PlanetSpawnerTimeUpgradeConfig;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import lombok.experimental.UtilityClass;
import org.bukkit.Bukkit;
import org.jetbrains.annotations.NotNull;

import java.util.*;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@UtilityClass
public class PlanetUpgradesActions {

    public static void runInitiatorActionsAfterUpgrade(@NotNull MLPPlayer player,
                                                       @NotNull RemotePlanetData planetData,
                                                       @NotNull PlanetUpgrade planetUpgrade) {
        final List<@NotNull String> actionsForInitiator = switch (planetUpgrade) {
            case SIZE -> {
                final int nextUpgrade = planetData.getSizeUpgrade() + 1;
                final PlanetConfig config = planetData.getPlanetConfig();
                final PlanetSizeUpgradeConfig upgradeConfig = config.upgrades().sizeUpgrades();
                final PlanetSizeUpgrade upgrade = upgradeConfig.get(nextUpgrade);
                yield upgrade.actionsForInitiator();
            }
            case MEMBER_LIMIT -> {
                final int nextUpgrade = planetData.getMemberLimitUpgrade() + 1;
                final PlanetConfig config = planetData.getPlanetConfig();
                final PlanetMemberLimitUpgradeConfig upgradeConfig = config.upgrades().memberLimitUpgrades();
                final PlanetMemberLimitUpgrade upgrade = upgradeConfig.get(nextUpgrade);
                yield upgrade.actionsForInitiator();
            }
            case BANK_LIMIT -> {
                final int nextUpgrade = planetData.getBankLimitUpgrade() + 1;
                final PlanetConfig config = planetData.getPlanetConfig();
                final PlanetBankLimitUpgradeConfig upgradeConfig = config.upgrades().bankLimitUpgrades();
                final PlanetBankLimitUpgrade upgrade = upgradeConfig.get(nextUpgrade);
                yield upgrade.actionsForInitiator();
            }
            case CROPS_GROWTH_SPEED -> {
                final int nextUpgrade = planetData.getCropsGrowthUpgrade() + 1;
                final PlanetConfig config = planetData.getPlanetConfig();
                final PlanetCropsGrowthUpgradeConfig upgradeConfig = config.upgrades().cropsGrowthUpgrades();
                final PlanetCropsGrowthUpgrade upgrade = upgradeConfig.get(nextUpgrade);
                yield upgrade.actionsForInitiator();
            }
            case GENERATOR_COOLDOWN -> {
                final int nextUpgrade = planetData.getGeneratorCooldownUpgrade() + 1;
                final PlanetConfig config = planetData.getPlanetConfig();
                final PlanetGeneratorCooldownUpgradeConfig upgradeConfig = config.upgrades().generatorCooldownUpgrades();
                final PlanetGeneratorCooldownUpgrade upgrade = upgradeConfig.get(nextUpgrade);
                yield upgrade.actionsForInitiator();
            }
            case SPAWNER_TIME -> {
                final int nextUpgrade = planetData.getSpawnerTimerUpgrade() + 1;
                final PlanetConfig config = planetData.getPlanetConfig();
                final PlanetSpawnerTimeUpgradeConfig upgradeConfig = config.upgrades().spawnerTimeUpgrades();
                final PlanetSpawnerTimeUpgrade upgrade = upgradeConfig.get(nextUpgrade);
                yield upgrade.actionsForInitiator();
            }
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
        final List<@NotNull String> actionsForMember = switch (planetUpgrade) {
            case SIZE -> {
                final int nextUpgrade = planetData.getSizeUpgrade() + 1;
                final PlanetConfig config = planetData.getPlanetConfig();
                final PlanetSizeUpgradeConfig upgradeConfig = config.upgrades().sizeUpgrades();
                final PlanetSizeUpgrade upgrade = upgradeConfig.get(nextUpgrade);
                yield upgrade.actionsForMembers();
            }
            case MEMBER_LIMIT -> {
                final int nextUpgrade = planetData.getMemberLimitUpgrade() + 1;
                final PlanetConfig config = planetData.getPlanetConfig();
                final PlanetMemberLimitUpgradeConfig upgradeConfig = config.upgrades().memberLimitUpgrades();
                final PlanetMemberLimitUpgrade upgrade = upgradeConfig.get(nextUpgrade);
                yield upgrade.actionsForMembers();
            }
            case BANK_LIMIT -> {
                final int nextUpgrade = planetData.getBankLimitUpgrade() + 1;
                final PlanetConfig config = planetData.getPlanetConfig();
                final PlanetBankLimitUpgradeConfig upgradeConfig = config.upgrades().bankLimitUpgrades();
                final PlanetBankLimitUpgrade upgrade = upgradeConfig.get(nextUpgrade);
                yield upgrade.actionsForMembers();
            }
            case CROPS_GROWTH_SPEED -> {
                final int nextUpgrade = planetData.getCropsGrowthUpgrade() + 1;
                final PlanetConfig config = planetData.getPlanetConfig();
                final PlanetCropsGrowthUpgradeConfig upgradeConfig = config.upgrades().cropsGrowthUpgrades();
                final PlanetCropsGrowthUpgrade upgrade = upgradeConfig.get(nextUpgrade);
                yield upgrade.actionsForMembers();
            }
            case GENERATOR_COOLDOWN -> {
                final int nextUpgrade = planetData.getGeneratorCooldownUpgrade() + 1;
                final PlanetConfig config = planetData.getPlanetConfig();
                final PlanetGeneratorCooldownUpgradeConfig upgradeConfig = config.upgrades().generatorCooldownUpgrades();
                final PlanetGeneratorCooldownUpgrade upgrade = upgradeConfig.get(nextUpgrade);
                yield upgrade.actionsForMembers();
            }
            case SPAWNER_TIME -> {
                final int nextUpgrade = planetData.getSpawnerTimerUpgrade() + 1;
                final PlanetConfig config = planetData.getPlanetConfig();
                final PlanetSpawnerTimeUpgradeConfig upgradeConfig = config.upgrades().spawnerTimeUpgrades();
                final PlanetSpawnerTimeUpgrade upgrade = upgradeConfig.get(nextUpgrade);
                yield upgrade.actionsForMembers();
            }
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
