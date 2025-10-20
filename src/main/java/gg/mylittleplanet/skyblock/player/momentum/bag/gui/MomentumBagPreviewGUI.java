package gg.mylittleplanet.skyblock.player.momentum.bag.gui;

import gg.mylittleplanet.IF.gui.GuiItem;
import gg.mylittleplanet.IF.pane.StaticPane;
import gg.mylittleplanet.IF.pane.util.Slot;
import gg.mylittleplanet.skyblock.gui.ConfigChestGUI;
import gg.mylittleplanet.skyblock.gui.GUIConfig;
import gg.mylittleplanet.skyblock.player.momentum.bag.MomentumBag;
import gg.mylittleplanet.skyblock.player.momentum.bag.reward.MomentumBagReward;
import gg.mylittleplanet.skyblock.player.momentum.bag.tier.MomentumBagTier;
import gg.mylittleplanet.toolkit.gui.pane.PaginatedMaskPane;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.jetbrains.annotations.NotNull;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

public class MomentumBagPreviewGUI extends ConfigChestGUI {

    private final NumberFormat numberFormat = INSTANCE.getCompactNumberFormat();
    private final PaginatedMaskPane itemsPane;
    private final StaticPane staticPane;

    private final @NotNull MomentumBag momentumBag;
    public MomentumBagPreviewGUI(@NotNull MomentumBag momentumBag) {
        super("momentum_bag_preview", Placeholder.parsed("id", momentumBag.id()));
        this.momentumBag = momentumBag;
        this.staticPane = new StaticPane(0, 0, 9, this.getRows());
        this.itemsPane = new PaginatedMaskPane(0, 0, 9, this.getRows());
        this.initialize();
    }

    @Override
    protected void fill() {
        final List<GuiItem> items = new ArrayList<>();
        for (MomentumBagTier tier : this.momentumBag.tiers())
            for (Map.Entry<MomentumBagReward, Double> reward : tier.rewards().entrySet())
                items.add(new GuiItem(reward.getKey().previewItem()
                        .setTagResolvers(
                                Placeholder.parsed("chance", this.numberFormat.format(reward.getValue()))
                        )
                        .build()));

        this.itemsPane.populateWithGuiItems(items, this.mask);
        this.updateButtons();

        this.addPane(this.itemsPane);
        this.addPane(this.staticPane);
    }

    private void updateButtons() {
        final GUIConfig.GUIButton previousPage = this.config.getItems().get("previous_page");
        final Slot previousPageSlot = Slot.fromIndex(previousPage.slot());
        if (this.itemsPane.getPage() > 0)
            this.staticPane.addItem(new GuiItem(previousPage.itemBuilder().build(), event -> {
                this.itemsPane.setPage(this.itemsPane.getPage() - 1);
                this.updateButtons();
                this.update();
            }), previousPageSlot);
        else
            this.staticPane.removeItem(previousPageSlot);

        final GUIConfig.GUIButton nextPage = this.config.getItems().get("next_page");
        final Slot nextPageSlot = Slot.fromIndex(nextPage.slot());
        if (this.itemsPane.getPage() < (this.itemsPane.getPages() - 1))
            this.staticPane.addItem(new GuiItem(nextPage.itemBuilder().build(), event -> {
                this.itemsPane.setPage(this.itemsPane.getPage() + 1);
                this.updateButtons();
                this.update();
            }), nextPageSlot);
        else
            this.staticPane.removeItem(nextPageSlot);
    }
}
