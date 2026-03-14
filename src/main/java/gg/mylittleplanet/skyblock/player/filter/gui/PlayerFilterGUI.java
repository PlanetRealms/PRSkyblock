package gg.mylittleplanet.skyblock.player.filter.gui;

import gg.mylittleplanet.toolkit.gui.button.GuiButton;
import gg.mylittleplanet.IF.pane.OutlinePane;
import gg.mylittleplanet.IF.pane.StaticPane;
import gg.mylittleplanet.IF.pane.util.Slot;
import gg.mylittleplanet.commons.utils.ColorUtils;
import gg.mylittleplanet.skyblock.gui.ConfigChestGUI;
import gg.mylittleplanet.skyblock.player.filter.PlayerFilter;
import gg.mylittleplanet.toolkit.builder.ItemBuilder;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;

public class PlayerFilterGUI extends ConfigChestGUI {

    private final PlayerFilterGUIConfig filterConfig;

    private final @NotNull PlayerFilter playerFilter;
    private final @NotNull OutlinePane itemsPane;
    private final @NotNull StaticPane staticPane;
    public PlayerFilterGUI(@NotNull PlayerFilter playerFilter) {
        super("player_filter");
        this.filterConfig = (PlayerFilterGUIConfig)super.config;

        this.playerFilter = playerFilter;
        this.itemsPane = new OutlinePane(9, this.getRows());
        this.itemsPane.applyMask(this.mask);

        this.staticPane = new StaticPane(9, this.getRows());

        this.initialize();
    }

    @Override
    protected void fill() {
        this.setOnBottomClick(event -> {
            final ItemStack itemStack = event.getCurrentItem();
            if (itemStack == null) return;

            final List<Material> filtered = this.playerFilter.getFilteredMaterials();
            if (this.mask.amountOfEnabledSlots() <= filtered.size()) return;

            final Material material = itemStack.getType();
            if (filtered.contains(material)) return;

            filtered.add(material);
            this.updateDefaults();
        });

        this.itemsPane.clear();
        for (Material material : new ArrayList<>(this.playerFilter.getFilteredMaterials())) {
            this.itemsPane.addItem(
                    new GuiButton(new ItemBuilder(material)
                            .lore(ColorUtils.color(this.filterConfig.getEntryLore()))
                            .build(), event -> {
                        this.playerFilter.getFilteredMaterials().remove(material);
                        this.updateDefaults();
                    })
            );
        }

        this.setButton(
                this.staticPane,
                "info",
                new TagResolver[0],
                event -> {}
        );

        this.addPane(Slot.fromIndex(0), this.itemsPane);
        this.addPane(Slot.fromIndex(0), this.staticPane);
    }
}
