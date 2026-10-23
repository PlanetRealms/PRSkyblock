package com.planetrealms.skyblock.meteor.listener;

import com.planetrealms.customblockdata.CustomBlockData;
import com.planetrealms.skyblock.actions.CustomActionManager;
import com.planetrealms.skyblock.actions.context.PlayerActionContext;
import com.planetrealms.protocol.annotation.PRListener;
import com.planetrealms.skyblock.block.BlockBreakHandler;
import com.planetrealms.skyblock.loot.table.LootReward;
import com.planetrealms.skyblock.loot.table.LootTable;
import com.planetrealms.skyblock.meteor.config.MeteorConfig;
import com.planetrealms.skyblock.meteor.loot.LuckyBlockPDC;
import com.planetrealms.skyblock.player.PRPlayer;
import com.planetrealms.skyblock.player.PRPlayerManager;
import org.bukkit.NamespacedKey;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;

import java.util.HashMap;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@PRListener
public class LuckyBlockMineListener implements Listener {
    private final PRPlayerManager playerManager = INSTANCE.getPlayerManager();
    private final CustomActionManager actionManager = INSTANCE.getCustomActionManager();

    {
        BlockBreakHandler.registerInternalHandler(EventPriority.HIGH, this::onMine);
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.HIGH)
    public void onMine(BlockBreakEvent event) {
        final Block block = event.getBlock();
        final Player player = event.getPlayer();
        if (!MeteorConfig.METEOR_WORLD.get().equals(block.getWorld().getName())) return;

        final CustomBlockData customBlockData = new CustomBlockData(block, INSTANCE);
        final NamespacedKey key = LuckyBlockPDC.INSTANCE.getNamespace();
        if (!customBlockData.has(key)) return;

        final LootTable loot = INSTANCE.getLootTableManager().get(MeteorConfig.LUCKY_BLOCK_LOOT_TABLE.get());
        final LootReward reward = loot.getDrop(player.getLocation());

        final PRPlayer prPlayer = this.playerManager.getFromCache(player.getUniqueId());
        final PlayerActionContext context = new PlayerActionContext(prPlayer);

        this.actionManager.runActionAsync(
                context,
                reward.actions(),
                new HashMap<>(),
                true
        );
    }
}
