package gg.mylittleplanet.skyblock.item.worth;

import gg.mylittleplanet.commons.utils.ColorUtils;
import gg.mylittleplanet.skyblock.item.FakeItemApplier;
import gg.mylittleplanet.skyblock.item.FakeItemData;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;

public class FakeItemWorthApplier implements FakeItemApplier {

    @Override
    public void accept(@NotNull MLPPlayer mlpPlayer, @NotNull FakeItemData fakeItemData) {
        final var itemMeta = fakeItemData.itemMeta();
        final int worth = ItemWorthConfig.getWorth(fakeItemData.material(), itemMeta);
        final int totalWorth = worth * fakeItemData.amount();
        final List<Component> lore = itemMeta.hasLore() ? new ArrayList<>(itemMeta.lore()) : new ArrayList<>();
        ItemWorthConfig.LORE.get().forEach(line -> {
            final Component colored = ColorUtils.color(
                    "§z" + line,
                    Placeholder.parsed("worth", String.valueOf(worth))
                    // FIXME whyyy does this start flickering. FUCK ME
                    //    it keeps resending the packets, so it needs to be the items still being different or the id being out of sync
                    //    https://minecraft.wiki/w/Java_Edition_protocol/Packets#Click_Container
                 //   Placeholder.parsed("total_worth", String.valueOf(totalWorth))
            );
            lore.add(colored.decorationIfAbsent(TextDecoration.ITALIC, TextDecoration.State.FALSE));
        });
        itemMeta.lore(lore);
    }
}
