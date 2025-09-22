package gg.mylittleplanet.skyblock.player.momentum.bag;

import gg.mylittleplanet.commons.utils.TimeUtils;
import gg.mylittleplanet.skyblock.actions.CustomActionManager;
import gg.mylittleplanet.skyblock.actions.context.PlayerActionContext;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.momentum.bag.pdc.MomentumBagPDC;
import gg.mylittleplanet.skyblock.player.momentum.bag.reward.MomentumBagReward;
import gg.mylittleplanet.skyblock.player.momentum.bag.tier.MomentumBagTier;
import gg.mylittleplanet.toolkit.builder.ConfigItemBuilder;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

import java.util.HashMap;
import java.util.Set;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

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

    public void redeem(@NotNull MLPPlayer player) {
        final CustomActionManager actionManager = INSTANCE.getCustomActionManager();
        for (MomentumBagTier tier : this.tiers) {
            final int amount = tier.getItemsToGive();
            for (int i = 0; i < amount; i++) {
                final MomentumBagReward reward = tier.getRandomCollection().next();
                actionManager.runAction(
                        new PlayerActionContext(player),
                        reward.actions(),
                        new HashMap<>()
                );
            }
        }
    }
}
