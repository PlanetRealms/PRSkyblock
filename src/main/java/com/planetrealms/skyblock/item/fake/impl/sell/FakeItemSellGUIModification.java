package com.planetrealms.skyblock.item.fake.impl.sell;

import com.planetrealms.IF.gui.type.util.Gui;
import com.planetrealms.commons.utils.ColorUtils;
import com.planetrealms.skyblock.item.fake.FakeItemData;
import com.planetrealms.skyblock.item.fake.FakeItemModification;
import com.planetrealms.skyblock.item.worth.ItemWorthConfig;
import com.planetrealms.skyblock.item.worth.SellGUI;
import com.planetrealms.skyblock.player.PRPlayer;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.jetbrains.annotations.NotNull;

public class FakeItemSellGUIModification extends FakeItemModification<FakeItemSellGUIConfig> {

    public FakeItemSellGUIModification(@NotNull String id, int orderIndex) {
        super(id, FakeItemSellGUIConfig.class, orderIndex);
    }


    @Override
    public boolean shouldApply(@NotNull PRPlayer holder, @NotNull FakeItemData data) {
        final var result = super.shouldApply(holder, data);
        if (!result) return false;

        final var player = holder.getOnlinePlayer();
        if (player == null) return false;  // should not happen, but make sure

        return Gui.getGui(player.getOpenInventory().getTopInventory()) instanceof SellGUI;
    }

    @Override
    public void apply(@NotNull PRPlayer player, @NotNull FakeItemData data) {
        final var config = this.getConfig();

        final var loreBuilder = data.getLoreBuilder();

        final var worth = ItemWorthConfig.getWorth(data.getMaterial(), data.getItemMeta());
        final var totalWorth = worth * data.getAmount();

        loreBuilder.addLines(
                0,
                this.getLorePrefix(),
                ColorUtils.color(
                        config.getLore(),
                        Placeholder.parsed("worth", String.valueOf(worth)),
                        Placeholder.parsed("total_worth", String.valueOf(totalWorth))
                )
        );

        loreBuilder.apply();
    }
}