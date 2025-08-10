package gg.mylittleplanet.skyblock.planet.upgrade.gui;

import gg.mylittleplanet.IF.adventuresupport.ComponentHolder;
import gg.mylittleplanet.IF.gui.GuiItem;
import gg.mylittleplanet.IF.gui.type.ChestGui;
import gg.mylittleplanet.IF.pane.Pane;
import gg.mylittleplanet.IF.pane.StaticPane;
import gg.mylittleplanet.skyblock.planet.PlanetInstance;
import gg.mylittleplanet.skyblock.planet.upgrade.PlanetSizeUpgrade;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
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

public class PlanetSizeUpgradeGUI extends ChestGui {
    private final StaticPane staticPane;

    private final TaskScheduler taskScheduler = INSTANCE.getTaskScheduler();

    private final MLPPlayer player;
    private final PlanetInstance planetInstance;
    private final PlanetSizeUpgrade nextUpgrade;

    public PlanetSizeUpgradeGUI(@NotNull MLPPlayer player, @NotNull PlanetInstance planetInstance, @NotNull PlanetSizeUpgrade nextUpgrade) {
        super(
                3,
                ComponentHolder.of(ColorUtils.color(
                        "<green>Planet Upgrade" // FIXME make configurable
                ))
        );

        this.player = player;
        this.planetInstance = planetInstance;
        this.nextUpgrade = nextUpgrade;

        this.staticPane = new StaticPane(4, 1, 1, 1, Pane.Priority.NORMAL);

        this.initialize();
    }

    private void initialize() {
        this.setOnGlobalClick(event -> event.setCancelled(true));

        staticPane.addItem(this.getUpgradeButton(), 0, 0);

        this.addPane(staticPane);
    }


    private GuiItem getUpgradeButton() {
        final PlanetRequirementContext context = new PlanetRequirementContext(player, planetInstance);

        return new GuiItem(
                nextUpgrade.itemBuilder().clone()
                        .setTagResolvers(this.parseRequirementPlaceholders(context).toArray(TagResolver[]::new))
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

    private List<TagResolver> parseRequirementPlaceholders(PlanetRequirementContext context) {
        final List<TagResolver> resolvers = new ArrayList<>();

        for (int i = 0; i < nextUpgrade.requirements().size(); i++) {
            resolvers.add(Placeholder.component(
                    "requirement_" + (i + 1),
                    nextUpgrade.requirements().get(i).isMet(context)
                            ? ColorUtils.color(nextUpgrade.requirements().get(i).getMetDescription())
                            : ColorUtils.color(nextUpgrade.requirements().get(i).getNotMetDescription())
            ));
        }

        return resolvers;
    }
}
