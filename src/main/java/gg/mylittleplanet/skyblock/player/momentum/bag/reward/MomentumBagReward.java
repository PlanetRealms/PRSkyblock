package gg.mylittleplanet.skyblock.player.momentum.bag.reward;

import gg.mylittleplanet.toolkit.builder.ConfigItemBuilder;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.Objects;

public record MomentumBagReward(
        @NotNull String id,
        @NotNull ConfigItemBuilder previewItem,
        @NotNull List<@NotNull String> actions,
        double chance
) {

    @Override
    public boolean equals(Object o) {
        if (o == null || this.getClass() != o.getClass()) return false;
        final MomentumBagReward that = (MomentumBagReward) o;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }
}
