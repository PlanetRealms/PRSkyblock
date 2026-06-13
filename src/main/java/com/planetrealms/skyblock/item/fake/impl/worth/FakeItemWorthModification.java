package com.planetrealms.skyblock.item.fake.impl.worth;

import com.planetrealms.commons.utils.ColorUtils;
import com.planetrealms.skyblock.item.fake.FakeItemData;
import com.planetrealms.skyblock.item.fake.FakeItemModification;
import com.planetrealms.skyblock.item.worth.ItemWorthConfig;
import com.planetrealms.skyblock.player.PRPlayer;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.jetbrains.annotations.NotNull;

public class FakeItemWorthModification extends FakeItemModification<FakeItemWorthConfig> {

    public FakeItemWorthModification(int orderIndex) {
        super("worth", FakeItemWorthConfig.class, orderIndex);
    }

    @Override
    public void apply(@NotNull PRPlayer player, @NotNull FakeItemData data) {
        final var meta = data.getItemMeta();

        final int worth = ItemWorthConfig.getWorth(data.getMaterial(), meta);
        if (worth <= 0) return; // don't apply if the item has no worth
        
        final int totalWorth = worth * data.getAmount();

        final var loreBuilder = data.getLoreBuilder();
        for (String line : this.getConfig().getLore()) {
            final Component colored = ColorUtils.color(
                    line,
                    Placeholder.parsed("worth", String.valueOf(worth)),
                    Placeholder.parsed("total_worth", String.valueOf(totalWorth))
            );
            loreBuilder.addLine(this.getLorePrefix(), colored);
        }

        loreBuilder.apply();
    }


}