package gg.mylittleplanet.skyblock.planet.upgrade.gui;

import gg.mylittleplanet.IF.adventuresupport.ComponentHolder;
import gg.mylittleplanet.IF.gui.GuiItem;
import gg.mylittleplanet.IF.gui.type.ChestGui;
import gg.mylittleplanet.IF.pane.Pane;
import gg.mylittleplanet.IF.pane.StaticPane;
import gg.mylittleplanet.skyblock.planet.PlanetInstance;
import gg.mylittleplanet.skyblock.planet.config.PlanetConfig;
import gg.mylittleplanet.skyblock.planet.data.PlanetData;
import gg.mylittleplanet.skyblock.planet.upgrade.PlanetUpgradesConfig;
import gg.mylittleplanet.skyblock.planet.upgrade.bank.PlanetBankLimitUpgrade;
import gg.mylittleplanet.skyblock.planet.upgrade.member.PlanetMemberLimitUpgrade;
import gg.mylittleplanet.skyblock.planet.upgrade.size.PlanetSizeUpgrade;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.requirement.ActionRequirement;
import gg.mylittleplanet.skyblock.requirement.planet.PlanetRequirementContext;
import gg.mylittleplanet.toolkit.task.TaskScheduler;
import gg.mylittleplanet.toolkit.task.Tasks;
import gg.mylittleplanet.toolkit.utils.ColorUtils;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

// FIXME make this configurable
public class PlanetUpgradeGUI extends ChestGui {
    private final StaticPane staticPane;

    private final TaskScheduler taskScheduler = INSTANCE.getTaskScheduler();

    private final MLPPlayer player;
    private final PlanetInstance planetInstance;
    private final PlanetSizeUpgrade nextSizeUpgrade;
    private final PlanetBankLimitUpgrade nextBankUpgrade;
    private final PlanetMemberLimitUpgrade nextMemberUpgrade;

    public PlanetUpgradeGUI(@NotNull MLPPlayer player, @NotNull PlanetInstance planetInstance) {
        super(
                3,
                ComponentHolder.of(ColorUtils.color(
                        planetInstance.getPlanetData().getPlanetConfig().upgrades().guiTitle()
                ))
        );

        this.player = player;
        this.planetInstance = planetInstance;

        final PlanetData planetData = planetInstance.getPlanetData();
        final PlanetConfig config = planetData.getPlanetConfig();
        final PlanetUpgradesConfig upgradesConfig = config.upgrades();
        this.nextSizeUpgrade = upgradesConfig.sizeUpgrades().get(planetData.getPlanetSizeUpgrade() + 1);
        this.nextBankUpgrade = upgradesConfig.bankLimitUpgrades().get(planetData.getPlanetBankLimitUpgrade() + 1);
        this.nextMemberUpgrade = upgradesConfig.memberLimitUpgrades().get(planetData.getPlanetMemberLimitUpgrade() + 1);

        this.staticPane = new StaticPane(4, 1, 1, 1, Pane.Priority.NORMAL);

        this.initialize();
    }

    private void initialize() {
        this.setOnGlobalClick(event -> event.setCancelled(true));

        final PlanetRequirementContext context = new PlanetRequirementContext(player, planetInstance);

        // FIXME show different item when level is maxed
        staticPane.addItem(this.getSizeUpgradeButton(context), 0, 0);
        staticPane.addItem(this.getMemberSizeUpgradeButton(context), 1, 0);
        staticPane.addItem(this.getBankSizeUpgradeButton(context), 2, 0);

        this.addPane(staticPane);
    }


    private GuiItem getSizeUpgradeButton(PlanetRequirementContext context) {
        return new GuiItem(
                nextSizeUpgrade.itemBuilder().clone()
                        .setTagResolvers(this.parseRequirementPlaceholders(
                                                context,
                                                nextSizeUpgrade.requirements()
                                        )
                                        .toArray(TagResolver[]::new)
                        )
                        .build(),
                event -> {
                    event.setCancelled(true);

                    taskScheduler.schedule(Tasks.sync(INSTANCE, ctx -> {
                        event.getWhoClicked().closeInventory(InventoryCloseEvent.Reason.PLUGIN);

                        planetInstance.upgradeIslandSizeAsync(player);
                    }));
                }
        );
    }

    private GuiItem getMemberSizeUpgradeButton(PlanetRequirementContext context) {
        return new GuiItem(
                nextMemberUpgrade.itemBuilder().clone()
                        .setTagResolvers(this.parseRequirementPlaceholders(
                                                context,
                                        nextMemberUpgrade.requirements()
                                        )
                                        .toArray(TagResolver[]::new)
                        )
                        .build(),
                event -> {
                    event.setCancelled(true);

                    taskScheduler.schedule(Tasks.sync(INSTANCE, ctx -> {
                        event.getWhoClicked().closeInventory(InventoryCloseEvent.Reason.PLUGIN);

                        final PlanetData planetData = planetInstance.getPlanetData();
                        planetData.setPlanetMemberLimitUpgrade(planetData.getPlanetMemberLimitUpgrade() + 1);
                    }));
                }
        );
    }

    private GuiItem getBankSizeUpgradeButton(PlanetRequirementContext context) {
        return new GuiItem(
                nextBankUpgrade.itemBuilder().clone()
                        .setTagResolvers(this.parseRequirementPlaceholders(
                                                context,
                                                nextBankUpgrade.requirements()
                                        )
                                        .toArray(TagResolver[]::new)
                        )
                        .build(),
                event -> {
                    event.setCancelled(true);

                    taskScheduler.schedule(Tasks.sync(INSTANCE, ctx -> {
                        event.getWhoClicked().closeInventory(InventoryCloseEvent.Reason.PLUGIN);

                        final PlanetData planetData = planetInstance.getPlanetData();
                        planetData.setPlanetBankLimitUpgrade(planetData.getPlanetBankLimitUpgrade() + 1);
                    }));
                }
        );
    }

    private List<TagResolver> parseRequirementPlaceholders(PlanetRequirementContext context, List<ActionRequirement> requirements) {
        final List<TagResolver> resolvers = new ArrayList<>();

        for (int i = 0; i < requirements.size(); i++) {
            resolvers.add(Placeholder.component(
                    "requirement_" + (i + 1),
                    requirements.get(i).isMet(context)
                            ? ColorUtils.color(requirements.get(i).getMetDescription())
                            : ColorUtils.color(requirements.get(i).getNotMetDescription())
            ));
        }

        return resolvers;
    }
}
