package gg.mylittleplanet.skyblock.planet.upgrade.gui;

import gg.mylittleplanet.toolkit.gui.button.GuiButton;
import gg.mylittleplanet.IF.pane.OutlinePane;
import gg.mylittleplanet.IF.pane.Pane;
import gg.mylittleplanet.IF.pane.StaticPane;
import gg.mylittleplanet.IF.pane.util.Slot;
import gg.mylittleplanet.protocol.DebugSourceImpl;
import gg.mylittleplanet.skyblock.gui.ConfigChestGUI;
import gg.mylittleplanet.skyblock.planet.PlanetManager;
import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetData;
import gg.mylittleplanet.skyblock.planet.remote.RemotePlanetManager;
import gg.mylittleplanet.skyblock.planet.remote.event.player.upgrade.RemotePlanetPlayerUpgradeEvent;
import gg.mylittleplanet.skyblock.planet.upgrade.PlanetUpgrade;
import gg.mylittleplanet.skyblock.planet.upgrade.PlanetUpgrades;
import gg.mylittleplanet.skyblock.planet.upgrade.impl.bank.PlanetBankLimitUpgrade;
import gg.mylittleplanet.skyblock.planet.upgrade.impl.crops.PlanetCropsGrowthUpgrade;
import gg.mylittleplanet.skyblock.planet.upgrade.impl.fishing.PlanetFishingTimeUpgrade;
import gg.mylittleplanet.skyblock.planet.upgrade.impl.generator.PlanetGeneratorCooldownUpgrade;
import gg.mylittleplanet.skyblock.planet.upgrade.impl.level.PlanetLevelRequirement;
import gg.mylittleplanet.skyblock.planet.upgrade.impl.level.PlanetLevelUpgrade;
import gg.mylittleplanet.skyblock.planet.upgrade.impl.level.PlanetLevelUpgradeStatus;
import gg.mylittleplanet.skyblock.planet.upgrade.impl.member.PlanetMemberLimitUpgrade;
import gg.mylittleplanet.skyblock.planet.upgrade.impl.spawner.amount.PlanetSpawnerAmountUpgrade;
import gg.mylittleplanet.skyblock.planet.upgrade.impl.spawner.time.PlanetSpawnerTimeUpgrade;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import gg.mylittleplanet.skyblock.requirement.Requirement;
import gg.mylittleplanet.skyblock.requirement.RequirementUtils;
import gg.mylittleplanet.skyblock.requirement.planet.RemotePlanetRequirementContext;
import gg.mylittleplanet.skyblock.utils.ErrorLog;
import gg.mylittleplanet.toolkit.message_queue.RemoteEventBus;
import gg.mylittleplanet.toolkit.task.TaskScheduler;
import gg.mylittleplanet.toolkit.task.Tasks;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.inventory.InventoryView;
import org.jetbrains.annotations.NotNull;

import java.util.Arrays;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Stream;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;
import static gg.mylittleplanet.skyblock.planet.remote.listener.player.upgrade.RemotePlanetPlayerUpgradeListener.handleUpgrade;
import static gg.mylittleplanet.skyblock.planet.upgrade.PlanetUpgradesChecks.handleFailedRequirements;
import static gg.mylittleplanet.skyblock.planet.upgrade.PlanetUpgradesActions.runInitiatorActionsAfterUpgrade;
import static gg.mylittleplanet.skyblock.planet.upgrade.PlanetUpgradesActions.runMemberActionsAfterUpgrade;

public class PlanetUpgradeGUI extends ConfigChestGUI {
    private final StaticPane staticPane;
    private final OutlinePane levelsPane;

    private final PlanetManager planetManager = INSTANCE.getPlanetManager();
    private final TaskScheduler taskScheduler = INSTANCE.getTaskScheduler();
    private final RemotePlanetManager remotePlanetManager = INSTANCE.getRemotePlanetManager();
    private final RemoteEventBus remoteEventBus = INSTANCE.getRemoteEventBus();
    private final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();

    private final MLPPlayer player;
    private final UUID playerId;
    private final UUID planetId;
    private final PlanetUpgrades planetUpgrades;

    public PlanetUpgradeGUI(@NotNull MLPPlayer player,
                            @NotNull RemotePlanetData remotePlanetData
    ) {
        super("planet_upgrades");

        this.player = player;
        this.playerId = player.getPlayerId();
        this.planetId = remotePlanetData.getPlanetId();
        this.planetUpgrades = remotePlanetData.getUpgrades();

        this.staticPane = new StaticPane(9, this.getRows(), Pane.Priority.NORMAL);
        this.levelsPane = new OutlinePane(9, this.getRows());
        this.levelsPane.applyMask(this.mask);

        this.initialize();
    }

    private RemotePlanetData getPlanetData() {
        return remotePlanetManager.getPlanetDataByPlanetId(planetId, false);
    }

    @Override
    protected void fill() {
        final RemotePlanetRequirementContext context = new RemotePlanetRequirementContext(this.getPlanetData());

        int index = 1;
        for (Map.Entry<@NotNull Integer, ?> entry : this.planetUpgrades.getUpgradeConfig(PlanetUpgrade.LEVEL).getUpgrades().entrySet()) {
            final PlanetLevelUpgrade upgrade = (PlanetLevelUpgrade) entry.getValue();

            this.levelsPane.addItem(this.getLevelUpgradeButton(context, upgrade, index));
            index++;
        }

        this.addItem(this.getMemberSizeUpgradeButton(context), "members");
        this.addItem(this.getBankLimitUpgradeButton(context), "bank_limit");
        this.addItem(this.getCropsGrowthUpgradeButton(context), "crops");
        this.addItem(this.getGeneratorCooldownUpgradeButton(context), "generator");
        this.addItem(this.getSpawnerTimeUpgradeButton(context), "spawner");
        this.addItem(this.getSpawnerAmountUpgradeButton(context), "spawner_amount");
        this.addItem(this.getFishingTimeUpgradeButton(context), "fishing");

        this.addPane(Slot.fromIndex(0), this.staticPane);
        this.addPane(Slot.fromIndex(0), this.levelsPane);
    }

    private void addItem(@NotNull GuiButton item, @NotNull String slotName) {
        for (int slot : this.items.get(slotName).slots())
            this.staticPane.addItem(item, Slot.fromIndex(slot));
    }

    private GuiButton getLevelUpgradeButton(RemotePlanetRequirementContext context, PlanetLevelUpgrade upgrade, int index) {
        final int level = this.planetUpgrades.getUpgradeLevel(PlanetUpgrade.LEVEL);
        final PlanetLevelUpgradeStatus status;
        if (index == level)
            status = PlanetLevelUpgradeStatus.IN_PROGRESS;
        else if (index < level)
            status = PlanetLevelUpgradeStatus.UNLOCKED;
        else
            status = PlanetLevelUpgradeStatus.LOCKED;

        return new GuiButton(
                upgrade.statusItems().get(status).clone()
                        .setTagResolvers(
                                Stream.concat(
                                        Stream.of(Placeholder.parsed("index", String.valueOf(index))),
                                        Arrays.stream(
                                                RequirementUtils.parseRequirementPlaceholders(
                                                        upgrade.requirements().stream().map(r -> (Requirement) r.requirement()).toList(),
                                                        context
                                                ).toArray(TagResolver[]::new)
                                        )
                                ).toArray(TagResolver[]::new)
                        )
                        .build(),
                event -> {
                    event.setCancelled(true);

                    this.taskScheduler.schedule(Tasks.sync(INSTANCE, ctx -> {
                        if (status != PlanetLevelUpgradeStatus.IN_PROGRESS) return;

                        final Player clicker = ((Player) event.getWhoClicked());
                        clicker.closeInventory(InventoryCloseEvent.Reason.PLUGIN);

                        if (handleFailedRequirements(
                                player,
                                upgrade.requirements()
                                        .stream()
                                        .map(PlanetLevelRequirement::requirement)
                                        .toList(),
                                this.getPlanetData()
                        )) return;

                        this.handleUpgradeAsync(PlanetUpgrade.LEVEL);
                    }));
                }
        );
    }


    private GuiButton getMemberSizeUpgradeButton(RemotePlanetRequirementContext context) {
        final PlanetMemberLimitUpgrade nextMemberUpgrade = planetUpgrades.getNextUpgradeInstance(PlanetUpgrade.MEMBER_LIMIT);
        return new GuiButton(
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

                        if (handleFailedRequirements(player, nextMemberUpgrade.requirements(), this.getPlanetData()))
                            return;

                        this.handleUpgradeAsync(PlanetUpgrade.MEMBER_LIMIT);
                    }));
                }
        );
    }

    private GuiButton getBankLimitUpgradeButton(RemotePlanetRequirementContext context) {
        final PlanetBankLimitUpgrade nextBankUpgrade = planetUpgrades.getNextUpgradeInstance(PlanetUpgrade.BANK_LIMIT);
        return new GuiButton(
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

                        if (handleFailedRequirements(player, nextBankUpgrade.requirements(), this.getPlanetData()))
                            return;

                        this.handleUpgradeAsync(PlanetUpgrade.BANK_LIMIT);
                    }));
                }
        );
    }

    private GuiButton getCropsGrowthUpgradeButton(RemotePlanetRequirementContext context) {
        final PlanetCropsGrowthUpgrade nextCropsGrowthUpgrade = planetUpgrades.getNextUpgradeInstance(PlanetUpgrade.CROPS_GROWTH_SPEED);
        return new GuiButton(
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

                        if (handleFailedRequirements(player, nextCropsGrowthUpgrade.requirements(), this.getPlanetData()))
                            return;

                        this.handleUpgradeAsync(PlanetUpgrade.CROPS_GROWTH_SPEED);
                    }));
                }
        );
    }

    private GuiButton getGeneratorCooldownUpgradeButton(RemotePlanetRequirementContext context) {
        final PlanetGeneratorCooldownUpgrade nextGeneratorCooldownUpgrade = planetUpgrades.getNextUpgradeInstance(PlanetUpgrade.GENERATOR_COOLDOWN);
        return new GuiButton(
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

                        if (handleFailedRequirements(player, nextGeneratorCooldownUpgrade.requirements(), this.getPlanetData()))
                            return;

                        this.handleUpgradeAsync(PlanetUpgrade.GENERATOR_COOLDOWN);
                    }));
                }
        );
    }

    private GuiButton getSpawnerTimeUpgradeButton(RemotePlanetRequirementContext context) {
        final PlanetSpawnerTimeUpgrade nextSpawnerTimeUpgrade = planetUpgrades.getNextUpgradeInstance(PlanetUpgrade.SPAWNER_TIME);
        return new GuiButton(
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

                        if (handleFailedRequirements(player, nextSpawnerTimeUpgrade.requirements(), this.getPlanetData()))
                            return;

                        this.handleUpgradeAsync(PlanetUpgrade.SPAWNER_TIME);
                    }));
                }
        );
    }

    private GuiButton getSpawnerAmountUpgradeButton(RemotePlanetRequirementContext context) {
        final PlanetSpawnerAmountUpgrade nextSpawnerAmountUpgrade = planetUpgrades.getNextUpgradeInstance(PlanetUpgrade.SPAWNER_AMOUNT);
        return new GuiButton(
                nextSpawnerAmountUpgrade.itemBuilder().clone()
                        .setTagResolvers(
                                RequirementUtils.parseRequirementPlaceholders(
                                        nextSpawnerAmountUpgrade.requirements().stream().map(r -> (Requirement) r).toList(),
                                        context
                                ).toArray(TagResolver[]::new)
                        )
                        .build(),
                event -> {
                    event.setCancelled(true);

                    taskScheduler.schedule(Tasks.sync(INSTANCE, ctx -> {
                        event.getWhoClicked().closeInventory(InventoryCloseEvent.Reason.PLUGIN);

                        if (handleFailedRequirements(player, nextSpawnerAmountUpgrade.requirements(), this.getPlanetData()))
                            return;

                        this.handleUpgradeAsync(PlanetUpgrade.SPAWNER_AMOUNT);
                    }));
                }
        );
    }

    private GuiButton getFishingTimeUpgradeButton(RemotePlanetRequirementContext context) {
        final PlanetFishingTimeUpgrade nextFishingTimeUpgrade = planetUpgrades.getNextUpgradeInstance(PlanetUpgrade.FISHING_TIME);
        return new GuiButton(
                nextFishingTimeUpgrade.itemBuilder().clone()
                        .setTagResolvers(
                                RequirementUtils.parseRequirementPlaceholders(
                                        nextFishingTimeUpgrade.requirements().stream().map(r -> (Requirement) r).toList(),
                                        context
                                ).toArray(TagResolver[]::new)
                        )
                        .build(),
                event -> {
                    event.setCancelled(true);

                    taskScheduler.schedule(Tasks.sync(INSTANCE, ctx -> {
                        event.getWhoClicked().closeInventory(InventoryCloseEvent.Reason.PLUGIN);

                        if (handleFailedRequirements(player, nextFishingTimeUpgrade.requirements(), this.getPlanetData()))
                            return;

                        this.handleUpgradeAsync(PlanetUpgrade.FISHING_TIME);
                    }));
                }
        );
    }

    private void handleUpgradeAsync(PlanetUpgrade upgrade) {
        taskScheduler.schedule(Tasks.async(INSTANCE, ctx ->
                planetManager.runActionLocalOrRemoteSync(
                        "planet_upgrade_gui",
                        player.getOnlinePlayer(),
                        planetId,
                        planet ->
                                handleUpgrade(playerId, planetId, upgrade)
                                        .thenAccept(result -> handleUpgradeResult(upgrade, result)),
                        (server, remotePlanetData) ->
                                remoteEventBus.postToServerAndWaitForResponse(
                                        new RemotePlanetPlayerUpgradeEvent(
                                                planetId,
                                                playerId,
                                                upgrade
                                        ),
                                        server
                                )
                                .thenAccept(result -> handleUpgradeResult(upgrade, result)),
                        () -> {
                        },
                        true
                )
        ));
    }

    private void handleUpgradeResult(PlanetUpgrade upgrade, boolean result) {
        if (!result) {
            ErrorLog.unexpectedError(
                    DebugSourceImpl.PLANET_UPGRADES,
                    playerId,
                    "Unexpectedly failed to execute upgrade " + upgrade + " planet on a remote server"
            );
            return;
        }

        final RemotePlanetData remotePlanetData = remotePlanetManager.getPlanetDataByPlanetId(planetId, false);

        final Player bukkitPlayer = Bukkit.getPlayer(playerId);
        if (bukkitPlayer != null) {
            final MLPPlayer mlpPlayer = playerManager.getFromCache(playerId);

            runInitiatorActionsAfterUpgrade(mlpPlayer, remotePlanetData, upgrade);
        }

        runMemberActionsAfterUpgrade(playerId, remotePlanetData, upgrade);

        Bukkit.getOnlinePlayers().stream()
                .map(Player::getOpenInventory)
                .map(InventoryView::getTopInventory)
                .filter(inv -> inv.getHolder() instanceof PlanetUpgradeGUI)
                .map(inv -> (PlanetUpgradeGUI) inv.getHolder())
                .flatMap(gui -> gui.getViewers().stream())
                .forEach(viewer -> {
                    final MLPPlayer viewerMlpPlayer = playerManager.getFromCache(viewer.getUniqueId());
                    // is purposefully showing it again so it will flicker and the player will notice the change
                    new PlanetUpgradeGUI(viewerMlpPlayer, remotePlanetData).show(viewer);
                });
    }
}
