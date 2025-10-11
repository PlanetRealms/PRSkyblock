package gg.mylittleplanet.skyblock.planet.upgrade.gui;

import gg.mylittleplanet.IF.gui.GuiItem;
import gg.mylittleplanet.IF.pane.Pane;
import gg.mylittleplanet.IF.pane.StaticPane;
import gg.mylittleplanet.IF.pane.util.Slot;
import gg.mylittleplanet.commons.utils.ColorUtils;
import gg.mylittleplanet.skyblock.config.MLPConfig;
import gg.mylittleplanet.skyblock.config.MLPMessages;
import gg.mylittleplanet.skyblock.gui.ConfigChestGUI;
import gg.mylittleplanet.skyblock.planet.PlanetManager;
import gg.mylittleplanet.skyblock.planet.config.PlanetConfig;
import gg.mylittleplanet.skyblock.planet.remote.ForwardRemotePlanetManager;
import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetData;
import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetManager;
import gg.mylittleplanet.skyblock.planet.upgrade.PlanetUpgradesConfig;
import gg.mylittleplanet.skyblock.planet.upgrade.impl.bank.PlanetBankLimitUpgrade;
import gg.mylittleplanet.skyblock.planet.upgrade.impl.crops.PlanetCropsGrowthUpgrade;
import gg.mylittleplanet.skyblock.planet.upgrade.impl.generator.PlanetGeneratorCooldownUpgrade;
import gg.mylittleplanet.skyblock.planet.upgrade.impl.member.PlanetMemberLimitUpgrade;
import gg.mylittleplanet.skyblock.planet.upgrade.impl.size.PlanetSizeUpgrade;
import gg.mylittleplanet.skyblock.planet.upgrade.impl.size.PlanetSizeUpgradeConfig;
import gg.mylittleplanet.skyblock.planet.upgrade.impl.spawner.PlanetSpawnerTimeUpgrade;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.requirement.Requirement;
import gg.mylittleplanet.skyblock.requirement.RequirementUtils;
import gg.mylittleplanet.skyblock.requirement.planet.RemotePlanetRequirementContext;
import gg.mylittleplanet.skyblock.server.remote.RemoteServerData;
import gg.mylittleplanet.skyblock.server.remote.RemoteServerManager;
import gg.mylittleplanet.skyblock.utils.ErrorLog;
import gg.mylittleplanet.toolkit.task.TaskScheduler;
import gg.mylittleplanet.toolkit.task.Tasks;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.jetbrains.annotations.NotNull;

import java.util.Optional;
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
    private final RemoteServerManager remoteServerManager = INSTANCE.getRemoteServerManager();
    private final ForwardRemotePlanetManager forwardRemotePlanetManager = INSTANCE.getForwardRemotePlanetManager();

    private final MLPPlayer player;
    private final Player bukkitPlayer;
    private final UUID playerId;
    private final UUID planetId;
    private final RemotePlanetData remotePlanetData;
    private final PlanetSizeUpgrade nextSizeUpgrade;
    private final PlanetBankLimitUpgrade nextBankUpgrade;
    private final PlanetMemberLimitUpgrade nextMemberUpgrade;
    private final PlanetCropsGrowthUpgrade nextCropsGrowthUpgrade;
    private final PlanetGeneratorCooldownUpgrade nextGeneratorCooldownUpgrade;
    private final PlanetSpawnerTimeUpgrade nextSpawnerTimeUpgrade;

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
        this.nextCropsGrowthUpgrade = upgradesConfig.cropsGrowthUpgrades().get(remotePlanetData.getCropsGrowthUpgrade() + 1);
        this.nextGeneratorCooldownUpgrade = upgradesConfig.generatorCooldownUpgrades().get(remotePlanetData.getGeneratorCooldownUpgrade() + 1);
        this.nextSpawnerTimeUpgrade = upgradesConfig.spawnerTimeUpgrades().get(remotePlanetData.getSpawnerTimerUpgrade() + 1);

        this.staticPane = new StaticPane(0, 0, 9, this.getRows(), Pane.Priority.NORMAL);

        this.initialize();
    }

    @Override
    protected void fill() {
        final RemotePlanetRequirementContext context = new RemotePlanetRequirementContext(player, remotePlanetData);

        this.addItem(this.getSizeUpgradeButton(context), "size");
        this.addItem(this.getMemberSizeUpgradeButton(context), "members");
        this.addItem(this.getBankLimitUpgradeButton(context), "bank_limit");
        this.addItem(this.getCropsGrowthUpgradeButton(context), "crops");
        this.addItem(this.getGeneratorCooldownUpgradeButton(context), "generator");
        this.addItem(this.getSpawnerTimeUpgradeButton(context), "spawner");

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

                        // planet is not loaded remotely, so we can normally handle it here
                        if (targetServer == null) {
                            if (!MLPConfig.CAN_HOST_PLANETS.get()) { // host mode is disabled
                                final Optional<RemoteServerData> server = this.remoteServerManager.findHostModeServer();
                                if (server.isEmpty()) {
                                    clicker.sendMessage(ColorUtils.color(MLPMessages.NO_SERVER_FOUND.get()));
                                    return;
                                }

                                final String serverId = server.get().serverId();
                                this.forwardRemotePlanetManager.forwardPlanetLoad(serverId, planetId)
                                        .thenAccept(remotePlanetData ->
                                                this.remotePlanetManager.upgradeRemotePlanetSize(clicker, serverId, planetId));
                                return;
                            }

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

                        // planet is not loaded remotely, so we can normally handle it here
                        if (targetServer == null) {
                            if (!MLPConfig.CAN_HOST_PLANETS.get()) { // host mode is disabled
                                final Optional<RemoteServerData> server = this.remoteServerManager.findHostModeServer();
                                if (server.isEmpty()) {
                                    bukkitPlayer.sendMessage(ColorUtils.color(MLPMessages.NO_SERVER_FOUND.get()));
                                    return;
                                }

                                final String serverId = server.get().serverId();
                                this.forwardRemotePlanetManager.forwardPlanetLoad(serverId, planetId)
                                        .thenAccept(remotePlanetData -> {
                                            this.remotePlanetManager.upgradeRemotePlanetMemberLimit(bukkitPlayer, serverId, planetId);

                                            runInitiatorActionsAfterMemberLimitUpgrade(player, remotePlanetData);
                                            runMemberActionsAfterMemberLimitUpgrade(playerId, remotePlanetData);
                                        });
                                return;
                            }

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

                        // planet is not loaded remotely, so we can normally handle it here
                        if (targetServer == null) {
                            if (!MLPConfig.CAN_HOST_PLANETS.get()) { // host mode is disabled
                                final Optional<RemoteServerData> server = this.remoteServerManager.findHostModeServer();
                                if (server.isEmpty()) {
                                    bukkitPlayer.sendMessage(ColorUtils.color(MLPMessages.NO_SERVER_FOUND.get()));
                                    return;
                                }

                                final String serverId = server.get().serverId();
                                this.forwardRemotePlanetManager.forwardPlanetLoad(serverId, planetId)
                                        .thenAccept(remotePlanetData -> {
                                            remotePlanetManager.upgradeRemotePlanetBankLimit(bukkitPlayer, serverId, planetId);

                                            runInitiatorActionsAfterBankLimitUpgrade(player, remotePlanetData);
                                            runMemberActionsAfterBankLimitUpgrade(playerId, remotePlanetData);
                                        });
                                return;
                            }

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

    private GuiItem getCropsGrowthUpgradeButton(RemotePlanetRequirementContext context) {
        return new GuiItem(
                nextCropsGrowthUpgrade.itemBuilder().clone()
                        .setTagResolvers(
                                RequirementUtils.parseRequirementPlaceholders(
                                        nextCropsGrowthUpgrade.requirements().stream().map(r -> (Requirement) r).toList(),
                                        context
                                ).toArray(TagResolver[]::new)
                        )
                        .build(),
                event -> {
                    event.setCancelled(true);

                    taskScheduler.schedule(Tasks.sync(INSTANCE, ctx -> {
                        event.getWhoClicked().closeInventory(InventoryCloseEvent.Reason.PLUGIN);

                        if (!this.passCropsGrowthSpeedChecks()) return;

                        final String targetServer = remotePlanetManager.getServerByPlanetId(planetId);

                        // planet is not loaded remotely, so we can normally handle it here
                        if (targetServer == null) {
                            if (!MLPConfig.CAN_HOST_PLANETS.get()) { // host mode is disabled
                                final Optional<RemoteServerData> server = this.remoteServerManager.findHostModeServer();
                                if (server.isEmpty()) {
                                    bukkitPlayer.sendMessage(ColorUtils.color(MLPMessages.NO_SERVER_FOUND.get()));
                                    return;
                                }

                                final String serverId = server.get().serverId();
                                this.forwardRemotePlanetManager.forwardPlanetLoad(serverId, planetId)
                                        .thenAccept(remotePlanetData -> {
                                            remotePlanetManager.upgradeRemotePlanetCropsGrowthSpeed(bukkitPlayer, serverId, planetId);

                                            runInitiatorActionsAfterCropsGrowthUpgrade(player, remotePlanetData);
                                            runMemberActionsAfterCropsGrowthUpgrade(playerId, remotePlanetData);
                                        });
                                return;
                            }

                            planetManager.resolveLocalPlanetInstanceAsync(bukkitPlayer, planetId)
                                    .thenAccept(planetInstance ->
                                            planetInstance.getPlanetData().upgradeCropsGrowthSpeed()
                                    );
                            return;
                        }

                        remotePlanetManager.upgradeRemotePlanetCropsGrowthSpeed(bukkitPlayer, targetServer, planetId);
                        // we know it will pass just fine and no callback event will be called. Only event
                        // to the other server to change the data
                        runInitiatorActionsAfterCropsGrowthUpgrade(player, remotePlanetData);
                        runMemberActionsAfterCropsGrowthUpgrade(playerId, remotePlanetData);
                    }));
                }
        );
    }

    private boolean passCropsGrowthSpeedChecks() {
        final int nextUpgrade = remotePlanetData.getCropsGrowthUpgrade() + 1;
        final PlanetConfig config = remotePlanetData.getPlanetConfig();
        final PlanetUpgradesConfig upgradesConfig = config.upgrades();
        final PlanetCropsGrowthUpgrade upgrade = upgradesConfig.cropsGrowthUpgrades().get(nextUpgrade);

        if (handleFailedRequirements(player, upgrade.requirements(), remotePlanetData))
            return false;

        return true;
    }

    private GuiItem getGeneratorCooldownUpgradeButton(RemotePlanetRequirementContext context) {
        return new GuiItem(
                nextGeneratorCooldownUpgrade.itemBuilder().clone()
                        .setTagResolvers(
                                RequirementUtils.parseRequirementPlaceholders(
                                        nextGeneratorCooldownUpgrade.requirements().stream().map(r -> (Requirement) r).toList(),
                                        context
                                ).toArray(TagResolver[]::new)
                        )
                        .build(),
                event -> {
                    event.setCancelled(true);

                    taskScheduler.schedule(Tasks.sync(INSTANCE, ctx -> {
                        event.getWhoClicked().closeInventory(InventoryCloseEvent.Reason.PLUGIN);

                        if (!this.passGeneratorCooldownUpgradeChecks()) return;

                        final String targetServer = remotePlanetManager.getServerByPlanetId(planetId);

                        // planet is loaded here, so we can normally handle it
                        if (targetServer == null) {
                            if (!MLPConfig.CAN_HOST_PLANETS.get()) { // host mode is disabled
                                final Optional<RemoteServerData> server = this.remoteServerManager.findHostModeServer();
                                if (server.isEmpty()) {
                                    bukkitPlayer.sendMessage(ColorUtils.color(MLPMessages.NO_SERVER_FOUND.get()));
                                    return;
                                }

                                final String serverId = server.get().serverId();
                                this.forwardRemotePlanetManager.forwardPlanetLoad(serverId, planetId)
                                        .thenAccept(remotePlanetData -> {
                                            remotePlanetManager.upgradeRemotePlanetGeneratorCooldown(bukkitPlayer, serverId, planetId);

                                            runInitiatorActionsAfterGeneratorCooldownUpgrade(player, remotePlanetData);
                                            runMemberActionsAfterGeneratorCooldownUpgrade(playerId, remotePlanetData);
                                        });
                                return;
                            }

                            planetManager.resolveLocalPlanetInstanceAsync(bukkitPlayer, planetId)
                                    .thenAccept(planetInstance ->
                                            planetInstance.getPlanetData().upgradeGeneratorCooldown()
                                    );
                            return;
                        }

                        remotePlanetManager.upgradeRemotePlanetGeneratorCooldown(bukkitPlayer, targetServer, planetId);
                        // we know it will pass just fine and no callback event will be called. Only event
                        // to the other server to change the data
                        runInitiatorActionsAfterGeneratorCooldownUpgrade(player, remotePlanetData);
                        runMemberActionsAfterGeneratorCooldownUpgrade(playerId, remotePlanetData);
                    }));
                }
        );
    }

    private boolean passGeneratorCooldownUpgradeChecks() {
        final int nextUpgrade = remotePlanetData.getGeneratorCooldownUpgrade() + 1;
        final PlanetConfig config = remotePlanetData.getPlanetConfig();
        final PlanetUpgradesConfig upgradesConfig = config.upgrades();
        final PlanetGeneratorCooldownUpgrade upgrade = upgradesConfig.generatorCooldownUpgrades().get(nextUpgrade);

        if (handleFailedRequirements(player, upgrade.requirements(), remotePlanetData))
            return false;

        return true;
    }

    private GuiItem getSpawnerTimeUpgradeButton(RemotePlanetRequirementContext context) {
        return new GuiItem(
                nextSpawnerTimeUpgrade.itemBuilder().clone()
                        .setTagResolvers(
                                RequirementUtils.parseRequirementPlaceholders(
                                        nextSpawnerTimeUpgrade.requirements().stream().map(r -> (Requirement) r).toList(),
                                        context
                                ).toArray(TagResolver[]::new)
                        )
                        .build(),
                event -> {
                    event.setCancelled(true);

                    taskScheduler.schedule(Tasks.sync(INSTANCE, ctx -> {
                        event.getWhoClicked().closeInventory(InventoryCloseEvent.Reason.PLUGIN);

                        if (!this.passSpawnerTimeUpgradeChecks()) return;

                        final String targetServer = remotePlanetManager.getServerByPlanetId(planetId);

                        // planet is not loaded remotely, so we can normally handle it here
                        if (targetServer == null) {
                            if (!MLPConfig.CAN_HOST_PLANETS.get()) { // host mode is disabled
                                final Optional<RemoteServerData> server = this.remoteServerManager.findHostModeServer();
                                if (server.isEmpty()) {
                                    bukkitPlayer.sendMessage(ColorUtils.color(MLPMessages.NO_SERVER_FOUND.get()));
                                    return;
                                }

                                final String serverId = server.get().serverId();
                                this.forwardRemotePlanetManager.forwardPlanetLoad(serverId, planetId)
                                        .thenAccept(remotePlanetData -> {
                                            remotePlanetManager.upgradeRemotePlanetSpawnerTime(bukkitPlayer, serverId, planetId);

                                            runInitiatorActionsAfterSpawnerTimeUpgrade(player, remotePlanetData);
                                            runMemberActionsAfterSpawnerTimeUpgrade(playerId, remotePlanetData);
                                        });
                                return;
                            }

                            planetManager.resolveLocalPlanetInstanceAsync(bukkitPlayer, planetId)
                                    .thenAccept(planetInstance ->
                                            planetInstance.getPlanetData().upgradeSpawnerTimeUpgrade()
                                    );
                            return;
                        }

                        remotePlanetManager.upgradeRemotePlanetSpawnerTime(bukkitPlayer, targetServer, planetId);
                        // we know it will pass just fine and no callback event will be called. Only event
                        // to the other server to change the data
                        runInitiatorActionsAfterSpawnerTimeUpgrade(player, remotePlanetData);
                        runMemberActionsAfterSpawnerTimeUpgrade(playerId, remotePlanetData);
                    }));
                }
        );
    }

    private boolean passSpawnerTimeUpgradeChecks() {
        final int nextUpgrade = remotePlanetData.getGeneratorCooldownUpgrade() + 1;
        final PlanetConfig config = remotePlanetData.getPlanetConfig();
        final PlanetUpgradesConfig upgradesConfig = config.upgrades();
        final PlanetGeneratorCooldownUpgrade upgrade = upgradesConfig.generatorCooldownUpgrades().get(nextUpgrade);

        if (handleFailedRequirements(player, upgrade.requirements(), remotePlanetData))
            return false;

        return true;
    }
}
