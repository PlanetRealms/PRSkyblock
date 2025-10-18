package gg.mylittleplanet.skyblock.menu.gui;

import gg.mylittleplanet.IF.adventuresupport.ComponentHolder;
import gg.mylittleplanet.IF.gui.GuiItem;
import gg.mylittleplanet.IF.gui.type.ChestGui;
import gg.mylittleplanet.IF.pane.Pane;
import gg.mylittleplanet.IF.pane.PatternPane;
import gg.mylittleplanet.IF.pane.StaticPane;
import gg.mylittleplanet.IF.pane.util.Pattern;
import gg.mylittleplanet.IF.pane.util.Slot;
import gg.mylittleplanet.commons.utils.ColorUtils;
import gg.mylittleplanet.skyblock.actions.CustomActionManager;
import gg.mylittleplanet.skyblock.actions.context.PlayerActionContext;
import gg.mylittleplanet.skyblock.menu.config.MenuConfig;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.requirement.ActionRequirement;
import gg.mylittleplanet.skyblock.requirement.Requirement;
import gg.mylittleplanet.skyblock.requirement.RequirementUtils;
import gg.mylittleplanet.skyblock.requirement.player.PlayerRequirementContext;
import gg.mylittleplanet.toolkit.utils.PlaceholderUtils;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.*;
import java.util.function.BinaryOperator;
import java.util.function.Function;
import java.util.stream.Collectors;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

public class MenuGUI extends ChestGui {

    private final PatternPane patternPane;
    private final StaticPane staticPane;

    private final CustomActionManager actionManager = INSTANCE.getCustomActionManager();

    private final MLPPlayer player;
    private final MenuConfig config;
    private final TagResolver placeholderTag;

    public MenuGUI(@NotNull MLPPlayer player, @NotNull MenuConfig config) {
        super(
                config.pattern().length,
                ComponentHolder.of(ColorUtils.color(
                        config.title(),
                        PlaceholderUtils.getPlaceholderAPITag(player.getOnlinePlayer())
                ))
        );

        this.player = player;
        this.config = config;
        this.placeholderTag = PlaceholderUtils.getPlaceholderAPITag(player.getOnlinePlayer());

        final int rows = config.pattern().length;

        this.patternPane = new PatternPane(0, 0, 9, rows, Pane.Priority.LOW, new Pattern(config.pattern()));
        this.staticPane = new StaticPane(0, 0, 9, rows, Pane.Priority.NORMAL);

        this.initialize();
    }

    private void initialize() {
        this.setOnGlobalClick(event -> event.setCancelled(true));

        final Player bukkitPlayer = this.player.getOnlinePlayer();
        this.config.buttonMappings().forEach((key, value) ->
                this.patternPane.bindItem(
                        key,
                        new GuiItem(
                                value.setTagResolvers(
                                                this.placeholderTag
                                        )
                                        .build(),
                                event -> event.setCancelled(true)
                        )
                )
        );

        final Map<Integer, MenuConfig.MenuItem> sortedBySlots = this.config.items()
                .stream()
                .filter(menuItem -> menuItem.canView(this.player))
                .sorted(Comparator.comparingInt(MenuConfig.MenuItem::priority))
                .collect(Collectors.toMap(
                        MenuConfig.MenuItem::slot,
                        Function.identity(),
                        BinaryOperator.minBy(Comparator.comparingInt(MenuConfig.MenuItem::priority))
                ));
        sortedBySlots.forEach((slot, item) ->
                this.staticPane.addItem(this.getMenuItemButton(item), Slot.fromIndex(slot))
        );

        this.addPane(patternPane);
        this.addPane(staticPane);
    }

    private GuiItem getMenuItemButton(@NotNull MenuConfig.MenuItem item) {
        final PlayerRequirementContext context = new PlayerRequirementContext(player);

        final List<TagResolver> resolvers = new ArrayList<>(RequirementUtils.parseRequirementPlaceholders(
                item.globalRequirements().stream().map(r -> (Requirement) r).toList(),
                context
        ));
        resolvers.add(this.placeholderTag);

        return new GuiItem(
                item.itemBuilder().clone()
                        .setTagResolvers(
                                resolvers.toArray(TagResolver[]::new)
                        )
                        .build(),
                event -> {
                    event.setCancelled(true);

                    item.actions().stream()
                            .filter(menuActionData -> menuActionData.clickTypes().contains(event.getClick()))
                            .forEach(menuActionData -> {
                                final List<ActionRequirement> failedRequirements = new ArrayList<>(menuActionData.requirements().stream()
                                        .filter(requirement -> !requirement.isMet(context))
                                        .toList());
                                failedRequirements.addAll(item.globalRequirements().stream()
                                        .filter(requirement -> !requirement.isMet(context))
                                        .toList());

                                final PlayerActionContext actionContext = new PlayerActionContext(player);

                                if (!failedRequirements.isEmpty()) {
                                    failedRequirements.forEach(actionRequirement -> {
                                        this.actionManager.runAction(
                                                actionContext,
                                                actionRequirement.getParsedNotMetActions(),
                                                new HashMap<>()
                                        );
                                    });

                                    return;
                                }

                                this.actionManager.runAction(
                                        actionContext,
                                        menuActionData.actions(),
                                        new HashMap<>()
                                );
                            });
                }
        );
    }
}
