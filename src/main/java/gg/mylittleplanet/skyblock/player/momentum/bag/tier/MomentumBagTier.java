package gg.mylittleplanet.skyblock.player.momentum.bag.tier;

import gg.mylittleplanet.commons.random.RandomCollection;
import gg.mylittleplanet.skyblock.player.momentum.bag.reward.MomentumBagReward;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.jetbrains.annotations.NotNull;

import java.util.Set;

@Getter
@RequiredArgsConstructor
public final class MomentumBagTier {
    private final int itemsToGive;
    private final @NotNull Set<@NotNull MomentumBagReward> rewards;

    private transient RandomCollection<@NotNull MomentumBagReward> randomCollection;

    public @NotNull RandomCollection<@NotNull MomentumBagReward> getRandomCollection() {
        if (this.randomCollection == null) {
            this.randomCollection = new RandomCollection<>();
            for (MomentumBagReward reward : rewards)
                this.randomCollection.add(reward.chance(), reward);
        } // workaround cuz gson doesn't use the constructor

        return this.randomCollection;
    }
}
