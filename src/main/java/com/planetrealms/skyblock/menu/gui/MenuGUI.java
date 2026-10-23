package com.planetrealms.skyblock.menu.gui;

import com.planetrealms.IF.adventuresupport.ComponentHolder;
import com.planetrealms.IF.gui.GuiItem;
import com.planetrealms.toolkit.gui.button.GuiButton;
import com.planetrealms.IF.gui.type.ChestGui;
import com.planetrealms.IF.pane.Pane;
import com.planetrealms.IF.pane.PatternPane;
import com.planetrealms.IF.pane.StaticPane;
import com.planetrealms.IF.pane.util.Pattern;
import com.planetrealms.IF.pane.util.Slot;
import com.planetrealms.commons.utils.ColorUtils;
import com.planetrealms.skyblock.actions.CustomActionManager;
import com.planetrealms.skyblock.actions.context.PlayerActionContext;
import com.planetrealms.skyblock.menu.config.MenuConfig;
import com.planetrealms.skyblock.player.PRPlayer;
import com.planetrealms.skyblock.requirement.ActionRequirement;
import com.planetrealms.skyblock.requirement.Requirement;
import com.planetrealms.skyblock.requirement.RequirementUtils;
import com.planetrealms.skyblock.requirement.player.PlayerRequirementContext;
import me.clip.placeholderapi.PlaceholderAPI;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import org.jetbrains.annotations.NotNull;

import java.util.*;
import java.util.function.BinaryOperator;
import java.util.function.Function;
import java.util.stream.Collectors;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

public class MenuGUI extends ChestGui {
    private final PatternPane patternPane;
    private final StaticPane staticPane;

    private final CustomActionManager actionManager = INSTANCE.getCustomActionManager();

    private final PRPlayer player;
    private final MenuConfig config;

    public MenuGUI(@NotNull PRPlayer player, @NotNull MenuConfig config) {
        super(
                config.pattern().length,
                ComponentHolder.of(ColorUtils.color(
                        PlaceholderAPI.setPlaceholders(player.getOfflinePlayer(), config.title())
                ))
        );

        this.player = player;
        this.config = config;

        final int rows = config.pattern().length;

        this.patternPane = new PatternPane(9, rows, Pane.Priority.LOW, new Pattern(config.pattern()));
        this.staticPane = new StaticPane(9, rows, Pane.Priority.NORMAL);

        this.initialize();
    }

    private void initialize() {
        this.setOnGlobalClick(event -> event.setCancelled(true));

        this.config.buttonMappings().forEach((key, value) ->
                this.patternPane.bindItem(
                        key,
                        GuiButton.of(
                                value
                                        .parsePapiNow(this.player.getOfflinePlayer())
                                        .builder(),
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

        this.addPane(Slot.fromIndex(0), patternPane);
        this.addPane(Slot.fromIndex(0), staticPane);
    }

    private GuiItem getMenuItemButton(@NotNull MenuConfig.MenuItem item) {
        final PlayerRequirementContext context = new PlayerRequirementContext(player);

        final List<TagResolver> resolvers = new ArrayList<>(RequirementUtils.parseRequirementPlaceholders(
                item.globalRequirements().stream().map(r -> (Requirement) r).toList(),
                context
        ));

        return GuiButton.of(
                item.itemBuilder().clone()
                        .parsePapiNow(this.player.getOfflinePlayer())
                        .setTagResolvers(
                                resolvers.toArray(TagResolver[]::new)
                        )
                        .builder(),
                event -> {
                    event.setCancelled(true);

                    item.actions().stream()
                            .filter(menuActionData -> menuActionData.clickTypes().contains(event.getClick()))
                            .forEach(menuActionData -> {
                                final List<ActionRequirement> failedRequirements = new ArrayList<>(
                                        menuActionData.requirements().stream()
                                                .filter(requirement -> !requirement.isMet(context))
                                                .toList()
                                );
                                failedRequirements.addAll(
                                        item.globalRequirements().stream()
                                                .filter(requirement -> !requirement.isMet(context))
                                                .toList()
                                );

                                final PlayerActionContext actionContext = new PlayerActionContext(player);

                                if (!failedRequirements.isEmpty()) {
                                    failedRequirements.forEach(actionRequirement ->
                                            this.actionManager.runActionAsync(
                                                    actionContext,
                                                    actionRequirement.getParsedNotMetActions(),
                                                    new HashMap<>(),
                                                    false
                                            )
                                    );

                                    return;
                                }

                                this.actionManager.runActionAsync(
                                        actionContext,
                                        menuActionData.actions(),
                                        new HashMap<>(),
                                        false
                                );
                            });
                }
        );
    }
}
