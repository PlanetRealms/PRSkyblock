package gg.mylittleplanet.skyblock.item.fake.impl.sell;

import gg.mylittleplanet.commons.utils.ColorUtils;
import gg.mylittleplanet.skyblock.item.fake.FakeItemData;
import gg.mylittleplanet.skyblock.item.fake.FakeItemModification;
import gg.mylittleplanet.skyblock.item.worth.SellGUI;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import net.kyori.adventure.text.format.TextDecoration;
import org.jetbrains.annotations.NotNull;

public class FakeItemSellGUIModification extends FakeItemModification<FakeItemSellGUIConfig> {

    public FakeItemSellGUIModification(int orderIndex) {
        super("sell_gui", FakeItemSellGUIConfig.class, orderIndex);
    }
    

    @Override
    public boolean shouldApply(@NotNull MLPPlayer holder, @NotNull FakeItemData data) {
        final var result = super.shouldApply(holder, data);
        if (!result) return false;
        
        final var player = holder.getOnlinePlayer();
        if (player == null) return false;  // should not happen, but make sure
        
        return player.getOpenInventory().getTopInventory() instanceof SellGUI;
    }

    @Override
    public void apply(@NotNull MLPPlayer player, @NotNull FakeItemData data) {
        final var meta = data.getItemMeta();
        final var config = this.getConfig();

        final var loreBuilder = data.getLoreBuilder();
        
        loreBuilder.addLines(0, ColorUtils.color(config.getLeftClickLore()).stream()
                .map(line -> line.decorationIfAbsent(TextDecoration.ITALIC, TextDecoration.State.FALSE))
                .toList()
        );
        loreBuilder.addLines(1, ColorUtils.color(config.getRightClickLore()).stream()
                .map(line -> line.decorationIfAbsent(TextDecoration.ITALIC, TextDecoration.State.FALSE))
                .toList()
        );

        loreBuilder.apply();
    }
}