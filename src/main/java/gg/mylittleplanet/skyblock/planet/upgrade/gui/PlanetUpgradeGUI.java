package gg.mylittleplanet.skyblock.planet.upgrade.gui;

import gg.mylittleplanet.IF.gui.GuiItem;
import gg.mylittleplanet.IF.pane.Pane;
import gg.mylittleplanet.IF.pane.StaticPane;
import gg.mylittleplanet.IF.pane.util.Slot;
import gg.mylittleplanet.skyblock.gui.ConfigChestGUI;
import gg.mylittleplanet.skyblock.planet.PlanetManager;
import gg.mylittleplanet.skyblock.planet.config.PlanetConfig;
import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetData;
import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetManager;
import gg.mylittleplanet.skyblock.planet.upgrade.PlanetUpgradesConfig;
import gg.mylittleplanet.skyblock.planet.upgrade.impl.bank.PlanetBankLimitUpgrade;
import gg.mylittleplanet.skyblock.planet.upgrade.impl.crops.PlanetCropsGrowthSpeedUpgrade;
import gg.mylittleplanet.skyblock.planet.upgrade.impl.generator.PlanetGeneratorCooldownReductionUpgrade;
import gg.mylittleplanet.skyblock.planet.upgrade.impl.member.PlanetMemberLimitUpgrade;
import gg.mylittleplanet.skyblock.planet.upgrade.impl.size.PlanetSizeUpgrade;
import gg.mylittleplanet.skyblock.planet.upgrade.impl.size.PlanetSizeUpgradeConfig;
import gg.mylittleplanet.skyblock.planet.upgrade.impl.spawner.PlanetSpawnerTimeReductionUpgrade;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.requirement.Requirement;
import gg.mylittleplanet.skyblock.requirement.RequirementUtils;
import gg.mylittleplanet.skyblock.requirement.planet.RemotePlanetRequirementContext;
import gg.mylittleplanet.skyblock.utils.ErrorLog;
import gg.mylittleplanet.toolkit.task.TaskScheduler;
import gg.mylittleplanet.toolkit.task.Tasks;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;
import static gg.mylittleplanet.skyblock.planet.upgrade.PlanetUpgradesActions.*;
import static gg.mylittleplanet.skyblock.planet.upgrade.PlanetUpgradesChecks.handleFailedRequirements;

// FIXME upgrades have no fallback. What if on remote it fails??
public class PlanetUpgradeGUI extends ConfigChestGUI {
    private final StaticPane staticPane;

    private final TaskScheduler taskScheduler = INSTANCE.getTaskScheduler();
    private final PlanetManager planetManager = INSTANCE.getPlanetManager();
    private final RemotePlanetManager remotePlanetManager = INSTANCE.getRemotePlanetManager();

    private final MLPPlayer player;
    private final Player bukkitPlayer;
    private final UUID playerId;
    private final UUID planetId;
    private final RemotePlanetData remotePlanetData;
    private final PlanetSizeUpgrade nextSizeUpgrade;
    private final PlanetBankLimitUpgrade nextBankUpgrade;
    private final PlanetMemberLimitUpgrade nextMemberUpgrade;
    private final PlanetCropsGrowthSpeedUpgrade nextCropsGrowthSpeedUpgrade;
    private final PlanetGeneratorCooldownReductionUpgrade nextGeneratorCooldownReductionUpgrade;
    private final PlanetSpawnerTimeReductionUpgrade nextSpawnerTimeReductionUpgrade;

    public PlanetUpgradeGUI(@NotNull MLPPlayer player,
                            @NotNull RemotePlanetData remotePlanetData
    ) {
        super("planet_upgrades");

        this.player = player;
        this.bukkitPlayer = player.getOnlinePlayer();
        this.playerId = player.getPlayerId();
        this.planetId = remotePlanetData.getPlanetId();
        this.remotePlanetData = remotePlanetData;

        final PlanetConfig config = remotePlanetData.getPlanetConfig();
        final PlanetUpgradesConfig upgradesConfig = config.upgrades();
        this.nextSizeUpgrade = upgradesConfig.sizeUpgrades().get(remotePlanetData.getSizeUpgrade() + 1);
        this.nextBankUpgrade = upgradesConfig.bankLimitUpgrades().get(remotePlanetData.getBankLimitUpgrade() + 1);
        this.nextMemberUpgrade = upgradesConfig.memberLimitUpgrades().get(remotePlanetData.getMemberLimitUpgrade() + 1);
        this.nextCropsGrowthSpeedUpgrade = upgradesConfig.cropsGrowthSpeedUpgrades().get(remotePlanetData.getCropsGrowthSpeedUpgrade() + 1);
        this.nextGeneratorCooldownReductionUpgrade = upgradesConfig.generatorCooldownReductionUpgrades().get(remotePlanetData.getGeneratorCooldownReductionUpgrade() + 1);
        this.nextSpawnerTimeReductionUpgrade = upgradesConfig.spawnerTimeReductionUpgrades().get(remotePlanetData.getSpawnerTimerReductionUpgrade() + 1);

        this.staticPane = new StaticPane(0, 0, 9, this.getRows(), Pane.Priority.NORMAL);

        this.initialize();
    }

    @Override
    protected void fill() {
        final RemotePlanetRequirementContext context = new RemotePlanetRequirementContext(player, remotePlanetData);

        this.addItem(this.getSizeUpgradeButton(context), "size");
        this.addItem(this.getMemberSizeUpgradeButton(context), "members");
        this.addItem(this.getBankLimitUpgradeButton(context), "bank_limit");
        this.addItem(this.getCropsGrowthSpeedUpgradeButton(context), "crops");
        this.addItem(this.getGeneratorCooldownReductionUpgradeButton(context), "generator");
        this.addItem(this.getSpawnerTimeReductionUpgradeButton(context), "spawner");

        this.addPane(staticPane);
    }

    private void addItem(@NotNull GuiItem item, @NotNull String slot) {
        this.staticPane.addItem(item, Slot.fromIndex(this.config.getItems().get(slot).slot()));
    }

    private GuiItem getSizeUpgradeButton(RemotePlanetRequirementContext context) {
        return new GuiItem(
                nextSizeUpgrade.itemBuilder().clone()
                        .setTagResolvers(
                                RequirementUtils.parseRequirementPlaceholders(
                                        nextSizeUpgrade.requirements().stream().map(r -> (Requirement) r).toList(),
                                        context
                                ).toArray(TagResolver[]::new)
                        )
                        .build(),
                event -> {
                    event.setCancelled(true);

                    taskScheduler.schedule(Tasks.sync(INSTANCE, ctx -> {
                        final Player clicker = ((Player) event.getWhoClicked());
                        clicker.closeInventory(InventoryCloseEvent.Reason.PLUGIN);

                        if (!this.passSizeUpgradeChecks()) return;

                        final String targetServer = remotePlanetManager.getServerByPlanetId(planetId);

                        // planet is loaded here, so we can normally handle it
                        if (targetServer == null || targetServer.equals(INSTANCE.getServer().getName())) {
                            planetManager.resolveLocalPlanetInstanceAsync(bukkitPlayer, planetId)
                                    .thenAccept(planetInstance ->
                                            planetInstance.upgradeIslandSizeAsync(playerId)
                                                    .thenAccept(upgradeResult -> {
                                                        if (!upgradeResult) {
                                                            ErrorLog.unexpectedError(
                                                                    player,
                                                                    "Unexpectedly failed to upgrade island size on a remote server"
                                                            );
                                                            return;
                                                        }

                                                        runInitiatorActionsAfterUpgradeSize(player, remotePlanetData);
                                                        runMemberActionsAfterUpgradeSize(playerId, remotePlanetData);
                                                    })
                                    );
                            return;
                        }

                        remotePlanetManager.upgradeRemotePlanetSize(clicker, targetServer, planetId);
                        // if it's on remote we need to wait for a callback event and that's handled in the event listener
                        // RemotePlanetPlayerUpgradeSizeHandledListener
                    }));
                }
        );
    }

    private boolean passSizeUpgradeChecks() {
        final int nextUpgrade = remotePlanetData.getSizeUpgrade() + 1;
        final PlanetConfig config = remotePlanetData.getPlanetConfig();
        final PlanetSizeUpgradeConfig upgradeConfig = config.upgrades().sizeUpgrades();
        final PlanetSizeUpgrade upgrade = upgradeConfig.get(nextUpgrade);

        if (handleFailedRequirements(player, upgrade.requirements(), remotePlanetData))
            return false;

        return true;
    }

    private GuiItem getMemberSizeUpgradeButton(RemotePlanetRequirementContext context) {
        return new GuiItem(
                nextMemberUpgrade.itemBuilder().clone()
                        .setTagResolvers(
                                RequirementUtils.parseRequirementPlaceholders(
                                        nextMemberUpgrade.requirements().stream().map(r -> (Requirement) r).toList(),
                                        context
                                ).toArray(TagResolver[]::new)
                        )
                        .build(),
                event -> {
                    event.setCancelled(true);

                    taskScheduler.schedule(Tasks.sync(INSTANCE, ctx -> {
                        event.getWhoClicked().closeInventory(InventoryCloseEvent.Reason.PLUGIN);

                        if (!this.passMemberUpgradeChecks()) return;

                        final String targetServer = remotePlanetManager.getServerByPlanetId(planetId);

                        // planet is loaded here, so we can normally handle it
                        if (targetServer == null || targetServer.equals(INSTANCE.getServer().getName())) {
                            planetManager.resolveLocalPlanetInstanceAsync(bukkitPlayer, planetId)
                                    .thenAccept(planetInstance ->
                                            planetInstance.getPlanetData().upgradeMemberLimit()
                                    );
                            return;
                        }

                        remotePlanetManager.upgradeRemotePlanetMemberLimit(bukkitPlayer, targetServer, planetId);
                        // we know it will pass just fine and no callback event will be called. Only event
                        // to the other server to change the data
                        runInitiatorActionsAfterMemberLimitUpgrade(player, remotePlanetData);
                        runMemberActionsAfterMemberLimitUpgrade(playerId, remotePlanetData);
                    }));
                }
        );
    }

    private boolean passMemberUpgradeChecks() {
        final int nextUpgrade = remotePlanetData.getMemberLimitUpgrade() + 1;
        final PlanetConfig config = remotePlanetData.getPlanetConfig();
        final PlanetUpgradesConfig upgradesConfig = config.upgrades();
        final PlanetMemberLimitUpgrade upgrade = upgradesConfig.memberLimitUpgrades().get(nextUpgrade);

        if (handleFailedRequirements(player, upgrade.requirements(), remotePlanetData))
            return false;

        return true;
    }

    private GuiItem getBankLimitUpgradeButton(RemotePlanetRequirementContext context) {
        return new GuiItem(
                nextBankUpgrade.itemBuilder().clone()
                        .setTagResolvers(
                                RequirementUtils.parseRequirementPlaceholders(
                                        nextBankUpgrade.requirements().stream().map(r -> (Requirement) r).toList(),
                                        context
                                ).toArray(TagResolver[]::new)
                        )
                        .build(),
                event -> {
                    event.setCancelled(true);

                    taskScheduler.schedule(Tasks.sync(INSTANCE, ctx -> {
                        event.getWhoClicked().closeInventory(InventoryCloseEvent.Reason.PLUGIN);

                        if (!this.passBankUpgradeChecks()) return;

                        final String targetServer = remotePlanetManager.getServerByPlanetId(planetId);

                        // planet is loaded here, so we can normally handle it
                        if (targetServer == null || targetServer.equals(INSTANCE.getServer().getName())) {
                            planetManager.resolveLocalPlanetInstanceAsync(bukkitPlayer, planetId)
                                    .thenAccept(planetInstance ->
                                            planetInstance.getPlanetData().upgradeBankLimit()
                                    );
                            return;
                        }

                        remotePlanetManager.upgradeRemotePlanetBankLimit(bukkitPlayer, targetServer, planetId);
                        // we know it will pass just fine and no callback event will be called. Only event
                        // to the other server to change the data
                        runInitiatorActionsAfterBankLimitUpgrade(player, remotePlanetData);
                        runMemberActionsAfterBankLimitUpgrade(playerId, remotePlanetData);
                    }));
                }
        );
    }

    private boolean passBankUpgradeChecks() {
        final int nextUpgrade = remotePlanetData.getBankLimitUpgrade() + 1;
        final PlanetConfig config = remotePlanetData.getPlanetConfig();
        final PlanetUpgradesConfig upgradesConfig = config.upgrades();
        final PlanetBankLimitUpgrade upgrade = upgradesConfig.bankLimitUpgrades().get(nextUpgrade);

        if (handleFailedRequirements(player, upgrade.requirements(), remotePlanetData))
            return false;

        return true;
    }

    private GuiItem getCropsGrowthSpeedUpgradeButton(RemotePlanetRequirementContext context) {
        return new GuiItem(
                nextCropsGrowthSpeedUpgrade.itemBuilder().clone()
                        .setTagResolvers(
                                RequirementUtils.parseRequirementPlaceholders(
                                        nextCropsGrowthSpeedUpgrade.requirements().stream().map(r -> (Requirement) r).toList(),
                                        context
                                ).toArray(TagResolver[]::new)
                        )
                        .build(),
                event -> {
                    event.setCancelled(true);

                    taskScheduler.schedule(Tasks.sync(INSTANCE, ctx -> {
                        event.getWhoClicked().closeInventory(InventoryCloseEvent.Reason.PLUGIN);

                        if (!this.passCropsGrowthSpeedUpgradeChecks()) return;

                        final String targetServer = remotePlanetManager.getServerByPlanetId(planetId);

                        // planet is loaded here, so we can normally handle it
                        if (targetServer == null || targetServer.equals(INSTANCE.getServer().getName())) {
                            planetManager.resolveLocalPlanetInstanceAsync(bukkitPlayer, planetId)
                                    .thenAccept(planetInstance ->
                                            planetInstance.getPlanetData().upgradeCropsGrowthSpeed()
                                    );
                            return;
                        }

                        remotePlanetManager.upgradeRemotePlanetCropsGrowthSpeed(bukkitPlayer, targetServer, planetId);
                        // we know it will pass just fine and no callback event will be called. Only event
                        // to the other server to change the data
                        runInitiatorActionsAfterCropsGrowthSpeedUpgrade(player, remotePlanetData);
                        runMemberActionsAfterCropsGrowthSpeedUpgrade(playerId, remotePlanetData);
                    }));
                }
        );
    }

    private boolean passCropsGrowthSpeedUpgradeChecks() {
        final int nextUpgrade = remotePlanetData.getCropsGrowthSpeedUpgrade() + 1;
        final PlanetConfig config = remotePlanetData.getPlanetConfig();
        final PlanetUpgradesConfig upgradesConfig = config.upgrades();
        final PlanetCropsGrowthSpeedUpgrade upgrade = upgradesConfig.cropsGrowthSpeedUpgrades().get(nextUpgrade);

        if (handleFailedRequirements(player, upgrade.requirements(), remotePlanetData))
            return false;

        return true;
    }

    private GuiItem getGeneratorCooldownReductionUpgradeButton(RemotePlanetRequirementContext context) {
        return new GuiItem(
                nextGeneratorCooldownReductionUpgrade.itemBuilder().clone()
                        .setTagResolvers(
                                RequirementUtils.parseRequirementPlaceholders(
                                        nextGeneratorCooldownReductionUpgrade.requirements().stream().map(r -> (Requirement) r).toList(),
                                        context
                                ).toArray(TagResolver[]::new)
                        )
                        .build(),
                event -> {
                    event.setCancelled(true);

                    taskScheduler.schedule(Tasks.sync(INSTANCE, ctx -> {
                        event.getWhoClicked().closeInventory(InventoryCloseEvent.Reason.PLUGIN);

                        if (!this.passGeneratorCooldownReductionUpgradeChecks()) return;

                        final String targetServer = remotePlanetManager.getServerByPlanetId(planetId);

                        // planet is loaded here, so we can normally handle it
                        if (targetServer == null || targetServer.equals(INSTANCE.getServer().getName())) {
                            planetManager.resolveLocalPlanetInstanceAsync(bukkitPlayer, planetId)
                                    .thenAccept(planetInstance ->
                                            planetInstance.getPlanetData().upgradeGeneratorCooldownReduction()
                                    );
                            return;
                        }

                        remotePlanetManager.upgradeRemotePlanetGeneratorCooldownReduction(bukkitPlayer, targetServer, planetId);
                        // we know it will pass just fine and no callback event will be called. Only event
                        // to the other server to change the data
                        runInitiatorActionsAfterGeneratorCooldownReductionUpgrade(player, remotePlanetData);
                        runMemberActionsAfterGeneratorCooldownReductionUpgrade(playerId, remotePlanetData);
                    }));
                }
        );
    }

    private boolean passGeneratorCooldownReductionUpgradeChecks() {
        final int nextUpgrade = remotePlanetData.getGeneratorCooldownReductionUpgrade() + 1;
        final PlanetConfig config = remotePlanetData.getPlanetConfig();
        final PlanetUpgradesConfig upgradesConfig = config.upgrades();
        final PlanetGeneratorCooldownReductionUpgrade upgrade = upgradesConfig.generatorCooldownReductionUpgrades().get(nextUpgrade);

        if (handleFailedRequirements(player, upgrade.requirements(), remotePlanetData))
            return false;

        return true;
    }

    private GuiItem getSpawnerTimeReductionUpgradeButton(RemotePlanetRequirementContext context) {
        return new GuiItem(
                nextSpawnerTimeReductionUpgrade.itemBuilder().clone()
                        .setTagResolvers(
                                RequirementUtils.parseRequirementPlaceholders(
                                        nextSpawnerTimeReductionUpgrade.requirements().stream().map(r -> (Requirement) r).toList(),
                                        context
                                ).toArray(TagResolver[]::new)
                        )
                        .build(),
                event -> {
                    event.setCancelled(true);

                    taskScheduler.schedule(Tasks.sync(INSTANCE, ctx -> {
                        event.getWhoClicked().closeInventory(InventoryCloseEvent.Reason.PLUGIN);

                        if (!this.passSpawnerTimeReductionUpgradeChecks()) return;

                        final String targetServer = remotePlanetManager.getServerByPlanetId(planetId);

                        // planet is loaded here, so we can normally handle it
                        if (targetServer == null || targetServer.equals(INSTANCE.getServer().getName())) {
                            planetManager.resolveLocalPlanetInstanceAsync(bukkitPlayer, planetId)
                                    .thenAccept(planetInstance ->
                                            planetInstance.getPlanetData().upgradeSpawnerTimeReductionUpgrade()
                                    );
                            return;
                        }

                        remotePlanetManager.upgradeRemotePlanetSpawnerTimeReduction(bukkitPlayer, targetServer, planetId);
                        // we know it will pass just fine and no callback event will be called. Only event
                        // to the other server to change the data
                        runInitiatorActionsAfterSpawnerTimeReductionUpgrade(player, remotePlanetData);
                        runMemberActionsAfterSpawnerTimeReductionUpgrade(playerId, remotePlanetData);
                    }));
                }
        );
    }

    private boolean passSpawnerTimeReductionUpgradeChecks() {
        final int nextUpgrade = remotePlanetData.getGeneratorCooldownReductionUpgrade() + 1;
        final PlanetConfig config = remotePlanetData.getPlanetConfig();
        final PlanetUpgradesConfig upgradesConfig = config.upgrades();
        final PlanetGeneratorCooldownReductionUpgrade upgrade = upgradesConfig.generatorCooldownReductionUpgrades().get(nextUpgrade);

        if (handleFailedRequirements(player, upgrade.requirements(), remotePlanetData))
            return false;

        return true;
    }
}
