package com.planetrealms.skyblock.planet.upgrade.gui;

import com.planetrealms.IF.gui.GuiItem;
import com.planetrealms.toolkit.gui.button.GuiButton;
import com.planetrealms.IF.pane.OutlinePane;
import com.planetrealms.IF.pane.Pane;
import com.planetrealms.IF.pane.StaticPane;
import com.planetrealms.IF.pane.util.Slot;
import com.planetrealms.protocol.logging.DebugSourceImpl;
import com.planetrealms.skyblock.gui.ConfigChestGUI;
import com.planetrealms.skyblock.planet.PlanetManager;
import com.planetrealms.skyblock.planet.remote.RemotePlanetData;
import com.planetrealms.skyblock.planet.remote.RemotePlanetManager;
import com.planetrealms.skyblock.planet.remote.event.player.upgrade.RemotePlanetPlayerUpgradeEvent;
import com.planetrealms.skyblock.planet.upgrade.PlanetUpgrade;
import com.planetrealms.skyblock.planet.upgrade.PlanetUpgrades;
import com.planetrealms.skyblock.planet.upgrade.impl.bank.PlanetBankLimitUpgrade;
import com.planetrealms.skyblock.planet.upgrade.impl.crops.PlanetCropsGrowthUpgrade;
import com.planetrealms.skyblock.planet.upgrade.impl.fishing.PlanetFishingTimeUpgrade;
import com.planetrealms.skyblock.planet.upgrade.impl.generator.PlanetGeneratorCooldownUpgrade;
import com.planetrealms.skyblock.planet.upgrade.impl.level.PlanetLevelRequirement;
import com.planetrealms.skyblock.planet.upgrade.impl.level.PlanetLevelUpgrade;
import com.planetrealms.skyblock.planet.upgrade.impl.level.PlanetLevelUpgradeStatus;
import com.planetrealms.skyblock.planet.upgrade.impl.member.PlanetMemberLimitUpgrade;
import com.planetrealms.skyblock.planet.upgrade.impl.spawner.amount.PlanetSpawnerAmountUpgrade;
import com.planetrealms.skyblock.planet.upgrade.impl.spawner.time.PlanetSpawnerTimeUpgrade;
import com.planetrealms.skyblock.player.PRPlayer;
import com.planetrealms.skyblock.player.PRPlayerManager;
import com.planetrealms.skyblock.requirement.Requirement;
import com.planetrealms.skyblock.requirement.RequirementUtils;
import com.planetrealms.skyblock.requirement.planet.RemotePlanetRequirementContext;
import com.planetrealms.toolkit.message_queue.RemoteEventBus;
import com.planetrealms.toolkit.task.TaskScheduler;
import com.planetrealms.toolkit.task.Tasks;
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

import static com.planetrealms.skyblock.PRSkyblock.DEBUG_LOGGER;
import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;
import static com.planetrealms.skyblock.planet.remote.listener.player.upgrade.RemotePlanetPlayerUpgradeListener.handleUpgrade;
import static com.planetrealms.skyblock.planet.upgrade.PlanetUpgradesChecks.handleFailedRequirements;
import static com.planetrealms.skyblock.planet.upgrade.PlanetUpgradesActions.runInitiatorActionsAfterUpgrade;
import static com.planetrealms.skyblock.planet.upgrade.PlanetUpgradesActions.runMemberActionsAfterUpgrade;

public class PlanetUpgradeGUI extends ConfigChestGUI {
    private final StaticPane staticPane;
    private final OutlinePane levelsPane;

    private final PlanetManager planetManager = INSTANCE.getPlanetManager();
    private final TaskScheduler taskScheduler = INSTANCE.getTaskScheduler();
    private final RemotePlanetManager remotePlanetManager = INSTANCE.getRemotePlanetManager();
    private final RemoteEventBus remoteEventBus = INSTANCE.getRemoteEventBus();
    private final PRPlayerManager playerManager = INSTANCE.getPlayerManager();

    private final PRPlayer player;
    private final UUID playerId;
    private final UUID planetId;
    private final RemotePlanetData remotePlanetData;

    public PlanetUpgradeGUI(@NotNull PRPlayer player,
                            @NotNull RemotePlanetData remotePlanetData
    ) {
        super("planet_upgrades");

        this.player = player;
        this.playerId = player.getPlayerId();
        this.planetId = remotePlanetData.getPlanetId();
        this.remotePlanetData = remotePlanetData;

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
        for (Map.Entry<@NotNull Integer, ?> entry : this.remotePlanetData.getUpgradeConfig(PlanetUpgrade.LEVEL).getUpgrades().entrySet()) {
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

    private void addItem(@NotNull GuiItem item, @NotNull String slotName) {
        for (int slot : this.items.get(slotName).slots())
            this.staticPane.addItem(item, Slot.fromIndex(slot));
    }

    private GuiItem getLevelUpgradeButton(RemotePlanetRequirementContext context, PlanetLevelUpgrade upgrade, int index) {
        final int level = this.remotePlanetData.getUpgradeLevel(PlanetUpgrade.LEVEL);
        final PlanetLevelUpgradeStatus status;
        if (index == level)
            status = PlanetLevelUpgradeStatus.IN_PROGRESS;
        else if (index < level)
            status = PlanetLevelUpgradeStatus.UNLOCKED;
        else
            status = PlanetLevelUpgradeStatus.LOCKED;

        return GuiButton.of(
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
                        .builder(),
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


    private GuiItem getMemberSizeUpgradeButton(RemotePlanetRequirementContext context) {
        final PlanetMemberLimitUpgrade nextMemberUpgrade = remotePlanetData.getNextUpgradeInstance(PlanetUpgrade.MEMBER_LIMIT);
        return GuiButton.of(
                nextMemberUpgrade.itemBuilder().clone()
                        .setTagResolvers(
                                RequirementUtils.parseRequirementPlaceholders(
                                        nextMemberUpgrade.requirements().stream().map(r -> (Requirement) r).toList(),
                                        context
                                ).toArray(TagResolver[]::new)
                        )
                        .builder(),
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

    private GuiItem getBankLimitUpgradeButton(RemotePlanetRequirementContext context) {
        final PlanetBankLimitUpgrade nextBankUpgrade = remotePlanetData.getNextUpgradeInstance(PlanetUpgrade.BANK_LIMIT);
        return GuiButton.of(
                nextBankUpgrade.itemBuilder().clone()
                        .setTagResolvers(
                                RequirementUtils.parseRequirementPlaceholders(
                                        nextBankUpgrade.requirements().stream().map(r -> (Requirement) r).toList(),
                                        context
                                ).toArray(TagResolver[]::new)
                        )
                        .builder(),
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

    private GuiItem getCropsGrowthUpgradeButton(RemotePlanetRequirementContext context) {
        final PlanetCropsGrowthUpgrade nextCropsGrowthUpgrade = remotePlanetData.getNextUpgradeInstance(PlanetUpgrade.CROPS_GROWTH_SPEED);
        return GuiButton.of(
                nextCropsGrowthUpgrade.itemBuilder().clone()
                        .setTagResolvers(
                                RequirementUtils.parseRequirementPlaceholders(
                                        nextCropsGrowthUpgrade.requirements().stream().map(r -> (Requirement) r).toList(),
                                        context
                                ).toArray(TagResolver[]::new)
                        )
                        .builder(),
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

    private GuiItem getGeneratorCooldownUpgradeButton(RemotePlanetRequirementContext context) {
        final PlanetGeneratorCooldownUpgrade nextGeneratorCooldownUpgrade = remotePlanetData.getNextUpgradeInstance(PlanetUpgrade.GENERATOR_COOLDOWN);
        return GuiButton.of(
                nextGeneratorCooldownUpgrade.itemBuilder().clone()
                        .setTagResolvers(
                                RequirementUtils.parseRequirementPlaceholders(
                                        nextGeneratorCooldownUpgrade.requirements().stream().map(r -> (Requirement) r).toList(),
                                        context
                                ).toArray(TagResolver[]::new)
                        )
                        .builder(),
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

    private GuiItem getSpawnerTimeUpgradeButton(RemotePlanetRequirementContext context) {
        final PlanetSpawnerTimeUpgrade nextSpawnerTimeUpgrade = remotePlanetData.getNextUpgradeInstance(PlanetUpgrade.SPAWNER_TIME);
        return GuiButton.of(
                nextSpawnerTimeUpgrade.itemBuilder().clone()
                        .setTagResolvers(
                                RequirementUtils.parseRequirementPlaceholders(
                                        nextSpawnerTimeUpgrade.requirements().stream().map(r -> (Requirement) r).toList(),
                                        context
                                ).toArray(TagResolver[]::new)
                        )
                        .builder(),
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

    private GuiItem getSpawnerAmountUpgradeButton(RemotePlanetRequirementContext context) {
        final PlanetSpawnerAmountUpgrade nextSpawnerAmountUpgrade = remotePlanetData.getNextUpgradeInstance(PlanetUpgrade.SPAWNER_AMOUNT);
        return GuiButton.of(
                nextSpawnerAmountUpgrade.itemBuilder().clone()
                        .setTagResolvers(
                                RequirementUtils.parseRequirementPlaceholders(
                                        nextSpawnerAmountUpgrade.requirements().stream().map(r -> (Requirement) r).toList(),
                                        context
                                ).toArray(TagResolver[]::new)
                        )
                        .builder(),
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

    private GuiItem getFishingTimeUpgradeButton(RemotePlanetRequirementContext context) {
        final PlanetFishingTimeUpgrade nextFishingTimeUpgrade = remotePlanetData.getNextUpgradeInstance(PlanetUpgrade.FISHING_TIME);
        return GuiButton.of(
                nextFishingTimeUpgrade.itemBuilder().clone()
                        .setTagResolvers(
                                RequirementUtils.parseRequirementPlaceholders(
                                        nextFishingTimeUpgrade.requirements().stream().map(r -> (Requirement) r).toList(),
                                        context
                                ).toArray(TagResolver[]::new)
                        )
                        .builder(),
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
                                        .thenAccept(result -> handleUpgradeResult(upgrade, result))
                                        .exceptionally(ex -> {
                                            DEBUG_LOGGER.error(
                                                    DebugSourceImpl.PLANET_UPGRADES,
                                                    "Exception occurred while performing local planet upgrade " + upgrade + " for planet " + planetId,
                                                    ex
                                            );
                                            handleUpgradeResult(upgrade, false);
                                            return null;
                                        }),
                        (server, remotePlanetData) ->
                                remoteEventBus.postToServerAndWaitForResponse(
                                        new RemotePlanetPlayerUpgradeEvent(
                                                planetId,
                                                playerId,
                                                upgrade
                                        ),
                                        server
                                )
                                .thenAccept(result -> handleUpgradeResult(upgrade, Boolean.TRUE.equals(result)))
                                .exceptionally(ex -> {
                                    DEBUG_LOGGER.error(
                                            DebugSourceImpl.PLANET_UPGRADES,
                                            "Exception occurred while performing remote planet upgrade " + upgrade + " for planet " + planetId + " on server " + server,
                                            ex
                                    );
                                    handleUpgradeResult(upgrade, false);
                                    return null;
                                }),
                        () -> {
                        },
                        true
                )
        ));
    }

    private void handleUpgradeResult(PlanetUpgrade upgrade, boolean result) {
        if (!result) {
            DEBUG_LOGGER.error(
                    DebugSourceImpl.PLANET_UPGRADES,
                    playerId,
                    "Unexpectedly failed to execute upgrade " + upgrade + " planet on a remote server"
            );
            return;
        }

        final RemotePlanetData remotePlanetData = remotePlanetManager.getPlanetDataByPlanetId(planetId, false);

        final Player bukkitPlayer = Bukkit.getPlayer(playerId);
        if (bukkitPlayer != null) {
            final PRPlayer prPlayer = playerManager.getFromCache(playerId);

            runInitiatorActionsAfterUpgrade(prPlayer, remotePlanetData, upgrade);
        }

        runMemberActionsAfterUpgrade(playerId, remotePlanetData, upgrade);

        Bukkit.getOnlinePlayers().stream()
                .map(Player::getOpenInventory)
                .map(InventoryView::getTopInventory)
                .filter(inv -> inv.getHolder() instanceof PlanetUpgradeGUI)
                .map(inv -> (PlanetUpgradeGUI) inv.getHolder())
                .flatMap(gui -> gui.getViewers().stream())
                .forEach(viewer -> {
                    final PRPlayer viewerprPlayer = playerManager.getFromCache(viewer.getUniqueId());
                    // is purposefully showing it again so it will flicker and the player will notice the change
                    new PlanetUpgradeGUI(viewerprPlayer, remotePlanetData).show(viewer);
                });
    }
}
