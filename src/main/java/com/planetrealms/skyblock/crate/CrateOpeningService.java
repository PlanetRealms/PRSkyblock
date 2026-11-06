package com.planetrealms.skyblock.crate;

import com.planetrealms.commons.utils.ColorUtils;
import com.planetrealms.protocol.logging.DebugSourceImpl;
import com.planetrealms.skyblock.actions.context.PlayerActionContext;
import com.planetrealms.skyblock.crate.config.CrateConfig;
import com.planetrealms.skyblock.crate.config.CrateReward;
import com.planetrealms.skyblock.player.PRPlayer;
import com.planetrealms.skyblock.player.lost_items.PlayerItemDelivery;
import lombok.experimental.UtilityClass;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNullByDefault;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static com.planetrealms.skyblock.PRSkyblock.DEBUG_LOGGER;
import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@NotNullByDefault
@UtilityClass
public class CrateOpeningService {

    /**
     * Consumes keys and credits the selected rewards before the visual animation.
     */
    public @Nullable int[] open(Player player, CrateConfig crate, int count) {
        if (count < 1 || count > 5)
            throw new IllegalArgumentException("Invalid crate opening count: " + count);

        final PRPlayer prPlayer = INSTANCE.getPlayerManager().getFromCache(player.getUniqueId());
        if (prPlayer == null) return null;

        if (CrateKey.count(player, crate.getId()) < count) {
            player.sendMessage(ColorUtils.color(
                    "<red>You need " + count + " " + crate.getDisplayName() + " <red>keys to spin."
            ));
            return null;
        }

        final List<CrateReward> rewards = crate.getRewards();
        if (rewards.isEmpty()) return null;

        final Set<String> collected = new HashSet<>();
        final List<CrateReward> uniqueRewards = rewards.stream()
                .filter(CrateReward::isUniqueUntilComplete)
                .toList();
        for (final CrateReward reward : rewards)
            if (reward.isUniqueUntilComplete() && prPlayer.hasCollectedCrateReward(crate.getId(), reward.getId()))
                collected.add(reward.getId());

        int shards = prPlayer.getCrateShards(crate.getId());
        final int[] results = new int[count];
        final List<ItemStack> prizeItems = new ArrayList<>();
        final List<CrateReward> actionRewards = new ArrayList<>();
        // TODO: Remove these player-facing shard debug messages after testing.
        final List<String> debugMessages = new ArrayList<>();

        for (int lane = 0; lane < count; lane++) {
            if (!uniqueRewards.isEmpty() && uniqueRewards.stream().allMatch(reward -> collected.contains(reward.getId())))
                collected.clear();

            final boolean guaranteed = crate.getShardsRequired() > 0 && shards >= crate.getShardsRequired() - 1;
            final boolean hasGuaranteed = rewards.stream().anyMatch(reward ->
                    reward.isGuaranteed() && (!reward.isUniqueUntilComplete() || !collected.contains(reward.getId()))
            );

            final int winner;
            try {
                winner = crate.rollRewardIndex(reward ->
                        (!reward.isUniqueUntilComplete() || !collected.contains(reward.getId()))
                                && (!guaranteed || !hasGuaranteed || reward.isGuaranteed())
                );
            } catch (IllegalArgumentException exception) {
                player.sendMessage(ColorUtils.color("<red>Invalid crate reward weights: " + exception.getMessage()));
                return null;
            }

            results[lane] = winner;
            final CrateReward reward = rewards.get(winner);
            final ItemStack[] items = reward.getItems();
            final boolean hasItems = items != null && Arrays.stream(items)
                    .anyMatch(item -> item != null && !item.isEmpty());
            if (!hasItems && reward.getActions().isEmpty()) {
                player.sendMessage(ColorUtils.color(
                        "<red>Crate reward " + reward.getId() + " has neither saved items nor actions."
                ));
                return null;
            }
            if (hasItems)
                for (final ItemStack item : items)
                    if (item != null && !item.isEmpty())
                        prizeItems.add(item.clone());
            if (!reward.getActions().isEmpty())
                actionRewards.add(reward);

            if (reward.isUniqueUntilComplete())
                collected.add(reward.getId());

            final int previousShards = shards;
            if (reward.isGuaranteed())
                shards = 0;
            else if (crate.getShardsRequired() > 0)
                shards = Math.min(crate.getShardsRequired(), shards + 1);

            final int gained = reward.isGuaranteed() ? 0 : shards - previousShards;
            debugMessages.add(
                    "<gray>[Crate Debug] <yellow>Spin " + (lane + 1) + ": +" + gained
                            + " shards, total " + shards + "/" + crate.getShardsRequired()
            );
            if (reward.isGuaranteed())
                debugMessages.add(
                        "<gray>[Crate Debug] <gold>Guaranteed reward: " + reward.getId()
                                + (guaranteed && hasGuaranteed ? " (pity triggered)" : " (natural roll)")
                );
        }

        if (!CrateKey.consume(player, crate.getId(), count)) {
            player.sendMessage(ColorUtils.color("<red>You no longer have enough crate keys."));
            return null;
        }

        prPlayer.setCrateShards(crate.getId(), shards);
        prPlayer.resetCollectedCrateRewards(crate.getId());
        for (final String rewardId : collected)
            prPlayer.collectCrateReward(crate.getId(), rewardId);

        if (!prizeItems.isEmpty())
            PlayerItemDelivery.deliver(prPlayer, prizeItems);

        for (final CrateReward reward : actionRewards)
            CrateOpeningService.runRewardActions(prPlayer, crate, reward);

        INSTANCE.getCrateModelManager().refreshHolograms(player);
        debugMessages.forEach(message -> player.sendMessage(ColorUtils.color(message)));
        return results;
    }

    public void runRewardActions(PRPlayer prPlayer, CrateConfig crate, CrateReward reward) {
        if (reward.getActions().isEmpty())
            return;

        final Player player = prPlayer.getOnlinePlayer();
        if (player == null)
            return;

        final HashMap<String, String> placeholders = new HashMap<>();
        placeholders.put("<crate_id>", crate.getId());
        placeholders.put("<reward_id>", reward.getId());

        INSTANCE.getCustomActionManager().runActionAsync(
                new PlayerActionContext(prPlayer),
                reward.getActions(),
                placeholders,
                false
        ).whenComplete((success, error) -> {
            if (error != null)
                DEBUG_LOGGER.error(
                        DebugSourceImpl.CUSTOM_ACTION,
                        player,
                        "Failed to run actions for crate reward " + crate.getId() + "/" + reward.getId(),
                        error
                );
            else if (!success)
                DEBUG_LOGGER.error(
                        DebugSourceImpl.CUSTOM_ACTION,
                        player,
                        "Actions failed for crate reward " + crate.getId() + "/" + reward.getId()
                );
        });
    }
}
