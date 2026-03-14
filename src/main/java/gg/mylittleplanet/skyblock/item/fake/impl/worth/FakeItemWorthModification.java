package gg.mylittleplanet.skyblock.item.fake.impl.worth;

import gg.mylittleplanet.commons.utils.ColorUtils;
import gg.mylittleplanet.skyblock.item.fake.FakeItemData;
import gg.mylittleplanet.skyblock.item.fake.FakeItemModification;
import gg.mylittleplanet.skyblock.item.worth.ItemWorthConfig;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.jetbrains.annotations.NotNull;

public class FakeItemWorthModification extends FakeItemModification<FakeItemWorthConfig> {

    public FakeItemWorthModification(int orderIndex) {
        super("worth", FakeItemWorthConfig.class, orderIndex);
    }

    @Override
    public void apply(@NotNull MLPPlayer player, @NotNull FakeItemData data) {
        final var meta = data.getItemMeta();

        final int worth = ItemWorthConfig.getWorth(data.getMaterial(), meta);
        if (worth <= 0) return; // don't apply if the item has no worth
        
        final int totalWorth = worth * data.getAmount();

        final var loreBuilder = data.getLoreBuilder();
        for (String line : this.getConfig().getLore()) {
            final Component colored = ColorUtils.color(
                    this.getLorePrefix() + line,
                    Placeholder.parsed("worth", String.valueOf(worth)),
                    Placeholder.parsed("total_worth", String.valueOf(totalWorth))
            );
            loreBuilder.addLine(colored.decorationIfAbsent(TextDecoration.ITALIC, TextDecoration.State.FALSE));
        }

        loreBuilder.apply();
    }


}