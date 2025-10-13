package gg.mylittleplanet.skyblock.meteor.listener;

import gg.mylittleplanet.customblockdata.CustomBlockData;
import gg.mylittleplanet.skyblock.actions.CustomActionManager;
import gg.mylittleplanet.skyblock.actions.context.PlayerActionContext;
import gg.mylittleplanet.skyblock.annotation.MLPListener;
import gg.mylittleplanet.skyblock.meteor.config.MeteorConfig;
import gg.mylittleplanet.skyblock.meteor.loot.LuckyBlockLoot;
import gg.mylittleplanet.skyblock.meteor.loot.LuckyBlockLootManager;
import gg.mylittleplanet.skyblock.meteor.loot.LuckyBlockPDC;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import org.bukkit.NamespacedKey;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;

import java.util.HashMap;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@MLPListener
public class LuckyBlockMineListener implements Listener {

    private final LuckyBlockLootManager luckyBlockLootManager = INSTANCE.getLuckyBlockLootManager();
    private final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();
    private final CustomActionManager actionManager = INSTANCE.getCustomActionManager();

    @EventHandler(ignoreCancelled = true)
    public void onMine(BlockBreakEvent event) {
        final Block block = event.getBlock();
        final Player player = event.getPlayer();
        if (!MeteorConfig.METEOR_WORLD.get().equals(block.getWorld().getName())) return;

        final CustomBlockData customBlockData = new CustomBlockData(block, INSTANCE);
        final NamespacedKey key = LuckyBlockPDC.INSTANCE.getNamespace();
        if (!customBlockData.has(key)) return;

        final LuckyBlockLoot loot = this.luckyBlockLootManager.getRandomLoot();

        final MLPPlayer mlpPlayer = this.playerManager.getFromCache(player.getUniqueId());
        final PlayerActionContext context = new PlayerActionContext(mlpPlayer);

        this.actionManager.runAction(
                context,
                loot.actions(),
                new HashMap<>()
        );
    }
}
