package gg.mylittleplanet.skyblock.planet.upgrade.gui;

import gg.mylittleplanet.IF.gui.GuiItem;
import gg.mylittleplanet.IF.pane.Pane;
import gg.mylittleplanet.IF.pane.StaticPane;
import gg.mylittleplanet.IF.pane.util.Slot;
import gg.mylittleplanet.commons.utils.ColorUtils;
import gg.mylittleplanet.event.bus.EventBus;
import gg.mylittleplanet.skyblock.config.MLPMessages;
import gg.mylittleplanet.skyblock.gui.ConfigChestGUI;
import gg.mylittleplanet.skyblock.message_queue.RemoteEvent;
import gg.mylittleplanet.skyblock.message_queue.RemoteEventBus;
import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetData;
import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetManager;
import gg.mylittleplanet.skyblock.planet.remote.event.player.upgrade.RemotePlanetPlayerUpgradeEvent;
import gg.mylittleplanet.skyblock.planet.upgrade.PlanetUpgrade;
import gg.mylittleplanet.skyblock.planet.upgrade.PlanetUpgrades;
import gg.mylittleplanet.skyblock.planet.upgrade.impl.bank.PlanetBankLimitUpgrade;
import gg.mylittleplanet.skyblock.planet.upgrade.impl.crops.PlanetCropsGrowthUpgrade;
import gg.mylittleplanet.skyblock.planet.upgrade.impl.generator.PlanetGeneratorCooldownUpgrade;
import gg.mylittleplanet.skyblock.planet.upgrade.impl.member.PlanetMemberLimitUpgrade;
import gg.mylittleplanet.skyblock.planet.upgrade.impl.size.PlanetSizeUpgrade;
import gg.mylittleplanet.skyblock.planet.upgrade.impl.spawner.PlanetSpawnerTimeUpgrade;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.requirement.Requirement;
import gg.mylittleplanet.skyblock.requirement.RequirementUtils;
import gg.mylittleplanet.skyblock.requirement.planet.RemotePlanetRequirementContext;
import gg.mylittleplanet.skyblock.server.remote.RemoteServerData;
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
import static gg.mylittleplanet.skyblock.planet.upgrade.PlanetUpgradesChecks.handleFailedRequirements;

public class PlanetUpgradeGUI extends ConfigChestGUI {
    private final StaticPane staticPane;

    private final TaskScheduler taskScheduler = INSTANCE.getTaskScheduler();
    private final RemotePlanetManager remotePlanetManager = INSTANCE.getRemotePlanetManager();
    private final RemoteEventBus remoteEventBus = INSTANCE.getRemoteEventBus();
    private final EventBus<RemoteEvent> localEventBus = INSTANCE.getLocalEventBus();

    private final MLPPlayer player;
    private final UUID playerId;
    private final UUID planetId;
    private final RemotePlanetData remotePlanetData;
    private final PlanetUpgrades planetUpgrades;

    public PlanetUpgradeGUI(@NotNull MLPPlayer player,
                            @NotNull RemotePlanetData remotePlanetData
    ) {
        super("planet_upgrades");

        this.player = player;
        this.playerId = player.getPlayerId();
        this.planetId = remotePlanetData.getPlanetId();
        this.remotePlanetData = remotePlanetData;
        this.planetUpgrades = remotePlanetData.getUpgrades();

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
        final PlanetSizeUpgrade nextSizeUpgrade = planetUpgrades.getNextUpgradeInstance(PlanetUpgrade.SIZE);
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

                        if (handleFailedRequirements(player, nextSizeUpgrade.requirements(), remotePlanetData)) return;

                        String targetServer = remotePlanetManager.getServerByPlanetId(planetId);
                        if (targetServer == null)
                            targetServer = this.findServer();

                        if (targetServer == null) {
                            this.fireUpgradeError();
                            return;
                        }

                        this.handleUpgrade(targetServer, PlanetUpgrade.SIZE);
                    }));
                }
        );
    }


    private GuiItem getMemberSizeUpgradeButton(RemotePlanetRequirementContext context) {
        final PlanetMemberLimitUpgrade nextMemberUpgrade = planetUpgrades.getNextUpgradeInstance(PlanetUpgrade.MEMBER_LIMIT);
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

                        if (handleFailedRequirements(player, nextMemberUpgrade.requirements(), remotePlanetData)) return;

                       String targetServer = remotePlanetManager.getServerByPlanetId(planetId);
                        if (targetServer == null)
                            targetServer = this.findServer();

                        if (targetServer == null) {
                            this.fireUpgradeError();
                            return;
                        }

                        this.handleUpgrade(targetServer, PlanetUpgrade.MEMBER_LIMIT);
                    }));
                }
        );
    }

    private GuiItem getBankLimitUpgradeButton(RemotePlanetRequirementContext context) {
        final PlanetBankLimitUpgrade nextBankUpgrade = planetUpgrades.getNextUpgradeInstance(PlanetUpgrade.BANK_LIMIT);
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

                        if (handleFailedRequirements(player, nextBankUpgrade.requirements(), remotePlanetData)) return;

                        String targetServer = remotePlanetManager.getServerByPlanetId(planetId);
                        if (targetServer == null)
                            targetServer = this.findServer();

                        if (targetServer == null) {
                            this.fireUpgradeError();
                            return;
                        }

                        this.handleUpgrade(targetServer, PlanetUpgrade.BANK_LIMIT);
                    }));
                }
        );
    }

    private GuiItem getCropsGrowthUpgradeButton(RemotePlanetRequirementContext context) {
        final PlanetCropsGrowthUpgrade nextCropsGrowthUpgrade = planetUpgrades.getNextUpgradeInstance(PlanetUpgrade.CROPS_GROWTH_SPEED);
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

                        if (handleFailedRequirements(player, nextCropsGrowthUpgrade.requirements(), remotePlanetData)) return;

                        String targetServer = remotePlanetManager.getServerByPlanetId(planetId);
                        if (targetServer == null)
                            targetServer = this.findServer();

                        if (targetServer == null) {
                            this.fireUpgradeError();
                            return;
                        }

                        this.handleUpgrade(targetServer, PlanetUpgrade.CROPS_GROWTH_SPEED);
                    }));
                }
        );
    }

    private GuiItem getGeneratorCooldownUpgradeButton(RemotePlanetRequirementContext context) {
        final PlanetGeneratorCooldownUpgrade nextGeneratorCooldownUpgrade = planetUpgrades.getNextUpgradeInstance(PlanetUpgrade.GENERATOR_COOLDOWN);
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

                        if (handleFailedRequirements(player, nextGeneratorCooldownUpgrade.requirements(), remotePlanetData)) return;

                       String targetServer = remotePlanetManager.getServerByPlanetId(planetId);
                        if (targetServer == null)
                            targetServer = this.findServer();

                        if (targetServer == null) {
                            this.fireUpgradeError();
                            return;
                        }

                        this.handleUpgrade(targetServer, PlanetUpgrade.GENERATOR_COOLDOWN);
                    }));
                }
        );
    }

    private GuiItem getSpawnerTimeUpgradeButton(RemotePlanetRequirementContext context) {
        final PlanetSpawnerTimeUpgrade nextSpawnerTimeUpgrade = planetUpgrades.getNextUpgradeInstance(PlanetUpgrade.SPAWNER_TIME);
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

                        if (handleFailedRequirements(player, nextSpawnerTimeUpgrade.requirements(), remotePlanetData)) return;

                        String targetServer = remotePlanetManager.getServerByPlanetId(planetId);
                        if (targetServer == null)
                            targetServer = this.findServer();

                        if (targetServer == null) {
                            this.fireUpgradeError();
                            return;
                        }


                        this.handleUpgrade(targetServer, PlanetUpgrade.SPAWNER_TIME);
                    }));
                }
        );
    }

    private void handleUpgrade(String targetServer, PlanetUpgrade upgrade) {
        final var event = new RemotePlanetPlayerUpgradeEvent(planetId, playerId, targetServer, upgrade);
        localEventBus.post(event);
        remoteEventBus.post(event);
    }

    private String findServer() {
        final Optional<RemoteServerData> data = INSTANCE.getRemoteServerManager().findHostModeServer(true);
        return data.map(RemoteServerData::serverId).orElse(null);
    }

    private void fireUpgradeError() {
        final Player bukkitPlayer = this.player.getOnlinePlayer();
        bukkitPlayer.sendMessage(ColorUtils.color(MLPMessages.UNEXPECTED_ERROR.get()));
        ErrorLog.unexpectedError("Unable to find an available server for upgrading a planet.");
    }
}
