package gg.mylittleplanet.skyblock.item.worth;

import gg.mylittleplanet.skyblock.item.FakeItemApplier;
import gg.mylittleplanet.skyblock.item.FakeItemData;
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

        // FIXME configurable and as a list
        lore.add(0, Component.text("Left-Click to put only this item up for sale.")
                .decorationIfAbsent(TextDecoration.ITALIC, TextDecoration.State.FALSE)
        );
        // FIXME configurable and as a list
        lore.add(1, Component.text("Right-Click to put all items of this type up for sale.")
                .decorationIfAbsent(TextDecoration.ITALIC, TextDecoration.State.FALSE)
        );

        meta.lore(lore);
    }
}
