package gg.mylittleplanet.skyblock.loot.custom.listener;

import gg.mylittleplanet.skyblock.actions.CustomActionManager;
import gg.mylittleplanet.skyblock.actions.context.PlayerActionContext;
import gg.mylittleplanet.skyblock.annotation.MLPListener;
import gg.mylittleplanet.skyblock.loot.LootTable;
import gg.mylittleplanet.skyblock.loot.custom.CustomLootAction;
import gg.mylittleplanet.skyblock.loot.custom.CustomLootActionManager;
import gg.mylittleplanet.skyblock.loot.custom.LootActionType;
import gg.mylittleplanet.skyblock.loot.custom.event.CustomLootActionEvent;
import gg.mylittleplanet.skyblock.planet.spawners.mobs.event.StackableMobKillEvent;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import org.bukkit.block.Block;
import org.bukkit.block.data.Ageable;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;

import java.util.HashMap;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@MLPListener
public class CustomLootListener implements Listener {
    private final CustomLootActionManager lootActionManager = INSTANCE.getCustomLootActionManager();
    private final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();
    private final CustomActionManager actionManager = INSTANCE.getCustomActionManager();

    @EventHandler(ignoreCancelled = true, priority = EventPriority.HIGH)
    // FIXME doesn't work with multiloot ability and internal block break events
    public void onBreak(BlockBreakEvent event) {
        final Block block = event.getBlock();
        final String name = block.getType().name();
        final Player player = event.getPlayer();
        this.fireLoot(player, LootActionType.MINING, name);

        if (block.getBlockData() instanceof Ageable ageable && ageable.getAge() != ageable.getMaximumAge()) return;

        this.fireLoot(player, LootActionType.FARMING, name);
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.HIGH)
    // FIXME doesn't work with multiloot ability
    public void onEntityKill(StackableMobKillEvent event) {
        final var killer = event.getKiller();
        if (killer == null) return;

        this.fireLoot(killer.getOnlinePlayer(), LootActionType.SLAYING, event.getEntity().getType().name());
    }

    private void fireLoot(Player player, LootActionType actionType, String name) {
        final CustomLootAction action = this.lootActionManager.get(actionType);
        if (action == null) return;

        final LootTable lootTable = action.lootTable().get(name);
        if (lootTable == null) return;

        final MLPPlayer mlpPlayer = this.playerManager.getFromCache(player.getUniqueId());

        new CustomLootActionEvent(mlpPlayer, actionType, name, lootTable).callEvent();
    }

    @EventHandler(ignoreCancelled = true)
    public void onCustomLoot(CustomLootActionEvent event) {
        final PlayerActionContext context = new PlayerActionContext(event.getPlayer());

        this.actionManager.runAction(
                context,
                event.getLootTable().weightedTable().next().actions(),
                new HashMap<>()
        );
    }
}
