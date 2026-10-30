package com.planetrealms.skyblock.crate;

import com.planetrealms.commons.utils.ColorUtils;
import com.planetrealms.skyblock.crate.config.CrateConfig;
import com.planetrealms.skyblock.crate.config.CrateReward;
import com.planetrealms.skyblock.player.PRPlayer;
import lombok.experimental.UtilityClass;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@UtilityClass
public class CrateOpeningService {

    /**
     * Reserves the physical keys and immediately credits the results so a logout
     * during the cosmetic animation cannot lose any paid rewards.
     */
    public @Nullable int[] open(@NotNull Player player, @NotNull CrateConfig crate, int count) {
        if (count < 1 || count > 5)
            throw new IllegalArgumentException("Invalid crate opening count: " + count);

        final PRPlayer prPlayer = INSTANCE.getPlayerManager().getFromCache(player.getUniqueId());
        if (prPlayer == null) return null;

        if (CrateKey.count(player, crate.id()) < count) {
            player.sendMessage(ColorUtils.color("<red>You need " + count + " " + crate.displayName() + " <red>keys to spin."));
            return null;
        }

        final List<CrateReward> rewards = crate.rewards();
        if (rewards.isEmpty()) return null;

        final Set<String> collected = new HashSet<>();
        for (final CrateReward reward : rewards)
            if (reward.isUniqueUntilComplete() && prPlayer.hasCollectedCrateReward(crate.id(), reward.getId()))
                collected.add(reward.getId());

        int shards = prPlayer.getCrateShards(crate.id());
        final int[] results = new int[count];
        final List<ItemStack> prizeItems = new ArrayList<>();

        for (int lane = 0; lane < count; lane++) {
            final List<CrateReward> exclusive = rewards.stream().filter(CrateReward::isUniqueUntilComplete).toList();
            if (!exclusive.isEmpty() && exclusive.stream().allMatch(reward -> collected.contains(reward.getId())))
                collected.clear();

            final boolean guaranteed = crate.shardsRequired() > 0 && shards + 1 >= crate.shardsRequired();
            final boolean hasGuaranteed = rewards.stream().anyMatch(reward ->
                    reward.isGuaranteed() && (!reward.isUniqueUntilComplete() || !collected.contains(reward.getId())));

            final int winner;
            try {
                winner = crate.rollRewardIndex(reward ->
                        (!reward.isUniqueUntilComplete() || !collected.contains(reward.getId()))
                                && (!guaranteed || !hasGuaranteed || reward.isGuaranteed()));
            } catch (IllegalArgumentException exception) {
                player.sendMessage(ColorUtils.color("<red>Invalid crate reward weights: " + exception.getMessage()));
                return null;
            }

            results[lane] = winner;
            final CrateReward reward = rewards.get(winner);
            final ItemStack[] items = reward.getItems();
            if (items == null || items.length == 0) {
                player.sendMessage(ColorUtils.color("<red>Crate reward " + reward.getId() + " has no saved items."));
                return null;
            }
            for (final ItemStack item : items)
                if (item != null && !item.isEmpty())
                    prizeItems.add(item.clone());

            if (reward.isUniqueUntilComplete())
                collected.add(reward.getId());

            if (reward.isGuaranteed())
                shards = 0;
            else if (crate.shardsRequired() > 0)
                shards = Math.min(crate.shardsRequired(), shards + 1);
        }

        if (!CrateKey.consume(player, crate.id(), count)) {
            player.sendMessage(ColorUtils.color("<red>You no longer have enough crate keys."));
            return null;
        }

        prPlayer.setCrateShards(crate.id(), shards);
        prPlayer.resetCollectedCrateRewards(crate.id());
        for (final String rewardId : collected)
            prPlayer.collectCrateReward(crate.id(), rewardId);

        if (!prizeItems.isEmpty()) {
            final var leftover = player.getInventory().addItem(prizeItems.toArray(ItemStack[]::new));
            leftover.values().forEach(item -> player.getWorld().dropItemNaturally(player.getLocation(), item));
        }

        return results;
    }
}
