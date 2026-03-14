package gg.mylittleplanet.skyblock.player.momentum.bag.gui;

import gg.mylittleplanet.IF.gui.GuiItem;
import gg.mylittleplanet.IF.pane.StaticPane;
import gg.mylittleplanet.IF.pane.util.Slot;
import gg.mylittleplanet.skyblock.gui.ConfigChestGUI;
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
        super("momentum_bag_preview");

        this.momentumBag = momentumBag;
        this.staticPane = new StaticPane(9, this.getRows());
        this.itemsPane = new PaginatedMaskPane(9, this.getRows());

        this.addResolver(Placeholder.parsed("id", momentumBag.id()));

        this.initialize();
    }

    @Override
    protected void fill() {
        final List<GuiItem> items = new ArrayList<>();
        for (MomentumBagTier tier : this.momentumBag.tiers())
            for (Map.Entry<MomentumBagReward, Double> reward : tier.rewards().entrySet())
                items.add(new GuiItem(
                        reward.getKey().previewItem()
                                .setTagResolvers(
                                        Placeholder.parsed("chance", this.numberFormat.format(reward.getValue()))
                                )
                                .build()
                ));

        this.itemsPane.populateWithGuiItems(items, this.mask);
        this.drawPageButtons(this.itemsPane, this.staticPane);

        this.addPane(Slot.fromIndex(0), this.itemsPane);
        this.addPane(Slot.fromIndex(0), this.staticPane);
    }
}
