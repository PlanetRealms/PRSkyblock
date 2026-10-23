package com.planetrealms.skyblock.player.momentum.bag;

import com.planetrealms.commons.utils.TimeUtils;
import com.planetrealms.skyblock.actions.CustomActionManager;
import com.planetrealms.skyblock.actions.context.PlayerActionContext;
import com.planetrealms.skyblock.player.PRPlayer;
import com.planetrealms.skyblock.player.momentum.bag.pdc.MomentumBagPDC;
import com.planetrealms.skyblock.player.momentum.bag.reward.MomentumBagReward;
import com.planetrealms.skyblock.player.momentum.bag.tier.MomentumBagTier;
import com.planetrealms.toolkit.builder.ConfigItemBuilder;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

import java.util.HashMap;
import java.util.Set;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

public record MomentumBag(
        @NotNull String id,
        int requiredStreak,
        @NotNull ConfigItemBuilder item,
        @NotNull Set<@NotNull MomentumBagTier> tiers
) {


    public @NotNull ItemStack itemStack(@NotNull Player player, long streakTime) {
        return item.clone()
                .setTagResolvers(
                        Placeholder.parsed("player", player.getName()),
                        Placeholder.parsed("time", TimeUtils.formatTime(streakTime))
                )
                .builder()
                .pdcKey(MomentumBagPDC.INSTANCE, this.id)
                .build();
    }

    public void redeem(@NotNull PRPlayer player) {
        final CustomActionManager actionManager = INSTANCE.getCustomActionManager();
        for (MomentumBagTier tier : this.tiers) {
            final int amount = tier.itemsToGive();
            for (int i = 0; i < amount; i++) {
                final MomentumBagReward reward = tier.randomCollection().next();
                actionManager.runActionAsync(
                        new PlayerActionContext(player),
                        reward.actions(),
                        new HashMap<>(),
                        true
                );
            }
        }
    }
}
