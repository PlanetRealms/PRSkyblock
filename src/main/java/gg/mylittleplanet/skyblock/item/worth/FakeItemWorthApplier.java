package gg.mylittleplanet.skyblock.item.worth;

import gg.mylittleplanet.commons.utils.ColorUtils;
import gg.mylittleplanet.skyblock.item.FakeItemStackApplier;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;

public class FakeItemWorthApplier implements FakeItemStackApplier {

    @Override
    public void accept(@NotNull MLPPlayer mlpPlayer, @NotNull ItemStack itemStack) {
        final int worth = ItemWorthConfig.getWorth(itemStack);
        itemStack.editMeta(meta -> ItemWorthConfig.LORE.get().forEach(line -> {
            final Component colored = ColorUtils.color(
                    line,
                    Placeholder.parsed("worth", String.valueOf(worth)),
                    Placeholder.parsed("total_worth", String.valueOf(worth * itemStack.getAmount()))
            );
            final List<Component> lore = meta.hasLore() ? new ArrayList<>(meta.lore()) : new ArrayList<>();
            lore.add(colored.decorationIfAbsent(TextDecoration.ITALIC, TextDecoration.State.FALSE));
            meta.lore(lore);
        }));
    }


}
