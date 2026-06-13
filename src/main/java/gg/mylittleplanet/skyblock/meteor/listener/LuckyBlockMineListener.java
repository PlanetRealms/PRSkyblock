package gg.mylittleplanet.skyblock.meteor.listener;

import gg.mylittleplanet.customblockdata.CustomBlockData;
import gg.mylittleplanet.skyblock.actions.CustomActionManager;
import gg.mylittleplanet.skyblock.actions.context.PlayerActionContext;
import gg.mylittleplanet.protocol.annotation.MLPListener;
import gg.mylittleplanet.skyblock.block.BlockBreakHandler;
import gg.mylittleplanet.skyblock.loot.table.LootReward;
import gg.mylittleplanet.skyblock.loot.table.LootTable;
import gg.mylittleplanet.skyblock.meteor.config.MeteorConfig;
import gg.mylittleplanet.skyblock.meteor.loot.LuckyBlockPDC;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import org.bukkit.NamespacedKey;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;

import java.util.HashMap;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@MLPListener
public class LuckyBlockMineListener implements Listener {
    private final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();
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

        final MLPPlayer mlpPlayer = this.playerManager.getFromCache(player.getUniqueId());
        final PlayerActionContext context = new PlayerActionContext(mlpPlayer);

        this.actionManager.runAction(
                context,
                reward.actions(),
                new HashMap<>()
        );
    }
}
