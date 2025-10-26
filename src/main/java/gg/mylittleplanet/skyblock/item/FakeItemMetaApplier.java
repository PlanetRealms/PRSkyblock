package gg.mylittleplanet.skyblock.item;

import gg.mylittleplanet.skyblock.player.MLPPlayer;
import org.bukkit.inventory.meta.ItemMeta;
import org.jetbrains.annotations.NotNull;

import java.util.function.BiConsumer;

public interface FakeItemMetaApplier extends BiConsumer<@NotNull MLPPlayer, @NotNull ItemMeta> {

    @Override
    @NotNull
    default FakeItemMetaApplier andThen(@NotNull BiConsumer<? super @NotNull MLPPlayer, ? super @NotNull ItemMeta> after) {
        return (p, m) -> {
            this.accept(p, m);
            after.accept(p, m);
        };
    }
}
