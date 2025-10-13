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
import gg.mylittleplanet.skyblock.requirement.player.PlayerRequirementContext;
import me.clip.placeholderapi.PlaceholderAPI;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.tag.Tag;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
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

    public MenuGUI(@NotNull MLPPlayer player, @NotNull MenuConfig config) {
        super(
                config.pattern().length,
                ComponentHolder.of(ColorUtils.color(
                        config.title(),
                        getPlaceholderTag(player.getOnlinePlayer())
                ))
        );

        this.player = player;
        this.config = config;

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
                                                getPlaceholderTag(bukkitPlayer)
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

        return new GuiItem(
                item.itemBuilder().clone()
                        .setTagResolvers(
                                getPlaceholderTag(player.getOnlinePlayer())
                        )
                        .build(),
                event -> {
                    event.setCancelled(true);

                    item.actions().stream()
                            .filter(menuActionData -> menuActionData.clickTypes().contains(event.getClick()))
                            .forEach(menuActionData -> {
                                final List<ActionRequirement> failedRequirements = menuActionData.requirements().stream()
                                        .filter(requirement -> !requirement.isMet(context))
                                        .toList();

                                final PlayerActionContext actionContext = new PlayerActionContext(player);

                                if (!failedRequirements.isEmpty()) {
                                    failedRequirements.forEach(actionRequirement ->
                                            this.actionManager.runAction(
                                                    actionContext,
                                                    actionRequirement.getNotMetActions(),
                                                    new HashMap<>()
                                            )
                                    );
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

    /**
     * Creates a tag resolver capable of resolving PlaceholderAPI tags for a given player.
     *
     * @param player the player
     * @return the tag resolver
     */
    private static @NotNull TagResolver getPlaceholderTag(@NotNull Player player) {
        return TagResolver.resolver("papi", (argumentQueue, context) -> {
            // Get the string placeholder that they want to use.
            final String papiPlaceholder = argumentQueue.popOr("papi tag requires an argument").value();

            // Then get PAPI to parse the placeholder for the given player.
            final String parsedPlaceholder = PlaceholderAPI.setPlaceholders(player, '%' + papiPlaceholder + '%');

            // We need to turn this ugly legacy string into a nice component.
            final Component componentPlaceholder = LegacyComponentSerializer.legacySection().deserialize(parsedPlaceholder);

            // Finally, return the tag instance to insert the placeholder!
            return Tag.selfClosingInserting(componentPlaceholder);
        });
    }
}
