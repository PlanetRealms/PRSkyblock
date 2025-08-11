package gg.mylittleplanet.skyblock.planet.upgrade.gui;

import gg.mylittleplanet.IF.adventuresupport.ComponentHolder;
import gg.mylittleplanet.IF.gui.GuiItem;
import gg.mylittleplanet.IF.gui.type.ChestGui;
import gg.mylittleplanet.IF.pane.Pane;
import gg.mylittleplanet.IF.pane.StaticPane;
import gg.mylittleplanet.skyblock.planet.PlanetInstance;
import gg.mylittleplanet.skyblock.planet.config.PlanetConfig;
import gg.mylittleplanet.skyblock.planet.data.PlanetData;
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

public class PlanetUpgradeGUI extends ChestGui {
    private final StaticPane staticPane;

    private final TaskScheduler taskScheduler = INSTANCE.getTaskScheduler();

    private final MLPPlayer player;
    private final PlanetInstance planetInstance;
    private final PlanetSizeUpgrade nextUpgrade;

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
        this.nextUpgrade = config.upgrades().sizeUpgrades().get(planetData.getPlanetSizeUpgrade() + 1);

        this.staticPane = new StaticPane(4, 1, 1, 1, Pane.Priority.NORMAL);

        this.initialize();
    }

    private void initialize() {
        this.setOnGlobalClick(event -> event.setCancelled(true));

        staticPane.addItem(this.getSizeUpgradeButton(), 0, 0);

        this.addPane(staticPane);
    }


    private GuiItem getSizeUpgradeButton() {
        final PlanetRequirementContext context = new PlanetRequirementContext(player, planetInstance);

        return new GuiItem(
                nextUpgrade.itemBuilder().clone()
                        .setTagResolvers(this.parseRequirementPlaceholders(
                                                context,
                                                nextUpgrade.requirements()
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

    private GuiItem getMemberSizeUpgradeButton() {
        // FIXME finish
        return null;
    }

    private GuiItem getBankSizeUpgradeButton() {
        // FIXME finish
        return null;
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
