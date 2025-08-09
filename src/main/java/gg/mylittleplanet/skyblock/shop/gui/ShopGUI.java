package gg.mylittleplanet.skyblock.shop.gui;

import gg.mylittleplanet.IF.adventuresupport.ComponentHolder;
import gg.mylittleplanet.IF.gui.GuiItem;
import gg.mylittleplanet.IF.gui.type.ChestGui;
import gg.mylittleplanet.IF.pane.Pane;
import gg.mylittleplanet.IF.pane.PatternPane;
import gg.mylittleplanet.IF.pane.StaticPane;
import gg.mylittleplanet.IF.pane.util.Pattern;
import gg.mylittleplanet.IF.pane.util.Slot;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.requirement.player.PlayerRequirementContext;
import gg.mylittleplanet.skyblock.shop.config.ShopConfig;
import gg.mylittleplanet.toolkit.utils.ColorUtils;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;

public class ShopGUI extends ChestGui {
    private final PatternPane patternPane;
    private final StaticPane staticPane;

    private final MLPPlayer player;
    private final ShopConfig config;

    public ShopGUI(@NotNull MLPPlayer player, @NotNull ShopConfig config) {
        super(
                config.pattern().length,
                ComponentHolder.of(ColorUtils.color(
                        config.title()
                ))
        );

        this.player = player;
        this.config = config;

        final int rows = config.pattern().length;
        System.out.println("ROWS = " + rows);

        this.patternPane = new PatternPane(0, 0, 9, rows, Pane.Priority.LOW, new Pattern(config.pattern()));
        this.staticPane = new StaticPane(0, 0, 9, rows, Pane.Priority.NORMAL);

        this.initialize();
    }

    private void initialize() {
        config.buttonMappings().forEach((key, value) -> {
            System.out.println("CONFIG BUILDER = " + value);
            patternPane.bindItem(
                    key,
                    new GuiItem(
                            value.build(),
                            event -> event.setCancelled(true)
                    )
            );
        });

        config.items().forEach(item -> {
            final int slot = item.slot();

            staticPane.addItem(
                    this.getShopItemButton(item),
                    Slot.fromIndex(slot)
            );
        });

        this.addPane(patternPane);
        this.addPane(staticPane);
    }


    private GuiItem getShopItemButton(@NotNull ShopConfig.ShopItem item) {
        return new GuiItem(
                item.itemBuilder()
                        .setTagResolvers(this.parseRequirementPlaceholders(item).toArray(TagResolver[]::new))
                        .build(),
                event -> {
                    event.setCancelled(true);
                    // FIXME continue and run actions for both requirement and just action
                }
        );
    }

    private List<TagResolver> parseRequirementPlaceholders(@NotNull ShopConfig.ShopItem item) {
        final PlayerRequirementContext context = new PlayerRequirementContext(player);
        final List<TagResolver> resolvers = new ArrayList<>();
        for (int i = 0; i < item.requirements().size(); i++) {
            resolvers.add(Placeholder.component(
                    "requirement_" + i,
                    item.requirements().get(i).isMet(context)
                            ? ColorUtils.color(item.requirements().get(i).getMetDescription())
                            : ColorUtils.color(item.requirements().get(i).getNotMetDescription())
            ));
        }

        return resolvers;
    }
}
