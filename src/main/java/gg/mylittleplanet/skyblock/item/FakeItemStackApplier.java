package gg.mylittleplanet.skyblock.item;

import gg.mylittleplanet.skyblock.player.MLPPlayer;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

import java.util.function.BiConsumer;

public interface FakeItemStackApplier extends BiConsumer<@NotNull MLPPlayer, @NotNull ItemStack> {

    @Override
    @NotNull
    default FakeItemStackApplier andThen(@NotNull BiConsumer<? super @NotNull MLPPlayer, ? super @NotNull ItemStack> after) {
        return (p, i) -> {
            this.accept(p, i);
            after.accept(p, i);
        };
    }
}
