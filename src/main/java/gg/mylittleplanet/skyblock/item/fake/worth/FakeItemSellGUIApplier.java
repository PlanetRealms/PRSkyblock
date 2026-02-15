package gg.mylittleplanet.skyblock.item.fake.worth;

import gg.mylittleplanet.commons.utils.ColorUtils;
import gg.mylittleplanet.skyblock.item.fake.FakeItemApplier;
import gg.mylittleplanet.skyblock.item.fake.FakeItemData;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextDecoration;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;

public class FakeItemSellGUIApplier implements FakeItemApplier {

    @Override
    public void accept(@NotNull MLPPlayer mlpPlayer, @NotNull FakeItemData fakeItemData) {
        final var player = mlpPlayer.getOnlinePlayer();
        if (player == null) return;

        // only show this lore if the player is in the sell GUI
        if (!(player.getOpenInventory().getTopInventory().getHolder() instanceof SellGUI)) return;

        final var meta = fakeItemData.itemMeta();

        final List<Component> lore = meta.hasLore() ? new ArrayList<>(meta.lore()) : new ArrayList<>();

        lore.addAll(0, ColorUtils.color(ItemWorthConfig.SellGUI.LORE_LEFT_CLICK.get()).stream()
                .map(line -> line.decorationIfAbsent(TextDecoration.ITALIC, TextDecoration.State.FALSE))
                .toList()
        );
        lore.addAll(1, ColorUtils.color(ItemWorthConfig.SellGUI.LORE_RIGHT_CLICK.get()).stream()
                .map(line -> line.decorationIfAbsent(TextDecoration.ITALIC, TextDecoration.State.FALSE))
                .toList()
        );

        meta.lore(lore);
    }
}
