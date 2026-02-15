package gg.mylittleplanet.skyblock.item.fake;

import gg.mylittleplanet.skyblock.player.MLPPlayer;
import org.jetbrains.annotations.NotNull;

import java.util.function.BiConsumer;

public interface FakeItemApplier extends BiConsumer<@NotNull MLPPlayer, @NotNull FakeItemData> {
}
