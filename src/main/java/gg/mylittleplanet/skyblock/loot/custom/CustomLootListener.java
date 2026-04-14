package gg.mylittleplanet.skyblock.loot.custom;

import gg.mylittleplanet.skyblock.actions.CustomActionManager;
import gg.mylittleplanet.skyblock.actions.context.PlayerActionContext;
import gg.mylittleplanet.protocol.annotation.MLPListener;
import gg.mylittleplanet.skyblock.loot.event.BlockLootDropEvent;
import gg.mylittleplanet.skyblock.loot.event.FishingLootDropEvent;
import gg.mylittleplanet.skyblock.loot.event.LootDropEvent;
import gg.mylittleplanet.skyblock.loot.event.LootDropEvent.DropCause;
import gg.mylittleplanet.skyblock.loot.event.StackableMobLootDropEvent;
import gg.mylittleplanet.skyblock.loot.table.LootReward;
import gg.mylittleplanet.skyblock.loot.table.LootTable;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import org.bukkit.Location;
import org.bukkit.block.Block;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.inventory.ItemStack;

import java.util.HashMap;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@MLPListener
public class CustomLootListener implements Listener {
    private final CustomLootActionManager lootActionManager = INSTANCE.getCustomLootActionManager();
    private final CustomActionManager actionManager = INSTANCE.getCustomActionManager();

    @EventHandler(ignoreCancelled = true, priority = EventPriority.HIGH)
    public void onBreak(LootDropEvent event) {
        final MLPPlayer player = event.getPlayer();
        final Player bukkitPlayer = player.getOnlinePlayer();
        System.out.println("Testing");

        final var cause = event.getCause();
        switch (cause) {
            case MINING, FARMING -> {
                final BlockLootDropEvent dropEvent = (BlockLootDropEvent) event;
                final Block block = dropEvent.getBlock();
                this.fireLoot(
                    player,
                    block.getLocation(),
                    cause,
                    block.getType().name()
                );
            }
            case SLAYING -> {
                final StackableMobLootDropEvent dropEvent =  (StackableMobLootDropEvent) event;
                final Entity entity = dropEvent.getEntity();

                this.fireLoot(
                    player,
                    entity.getLocation(),
                    cause,
                    entity.getType().name()
                );
            }
            case FISHING -> {
                final var fishingEvent = (FishingLootDropEvent) event;
                final ItemStack firstDrop = fishingEvent.getDrops().isEmpty()
                        ? null
                        : fishingEvent.getDrops().getFirst();

                if (firstDrop != null) {
                    this.fireLoot(
                            player,
                            bukkitPlayer.getLocation(),
                            cause,
                            firstDrop.getType().name()
                    );
                }
            }
        }
    }

    private void fireLoot(MLPPlayer player, Location location, DropCause dropCause, String name) {
        final CustomLootAction action = this.lootActionManager.get(dropCause);
        if (action == null) return;

        final LootTable lootTable = action.lootTable().get(name);
        if (lootTable == null) return;

        final LootReward reward = lootTable.getDrop(location);
        if (reward == null) return;

        final PlayerActionContext context = new PlayerActionContext(player);

        this.actionManager.runAction(
                context,
                reward.actions(),
                new HashMap<>()
        );
    }
}
