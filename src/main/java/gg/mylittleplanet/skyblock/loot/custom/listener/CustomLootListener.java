package gg.mylittleplanet.skyblock.loot.custom.listener;

import gg.mylittleplanet.skyblock.actions.CustomActionManager;
import gg.mylittleplanet.skyblock.actions.context.PlayerActionContext;
import gg.mylittleplanet.skyblock.annotation.MLPListener;
import gg.mylittleplanet.skyblock.loot.LootTable;
import gg.mylittleplanet.skyblock.loot.custom.CustomLootAction;
import gg.mylittleplanet.skyblock.loot.custom.CustomLootActionManager;
import gg.mylittleplanet.skyblock.loot.custom.LootActionType;
import gg.mylittleplanet.skyblock.loot.custom.event.CustomLootActionFireEvent;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import gg.mylittleplanet.skyblock.player.pet.PlayerPetInstance;
import gg.mylittleplanet.skyblock.player.pet.skin.ability.PetSkinAbilities;
import gg.mylittleplanet.skyblock.player.pet.skin.ability.impl.double_loot.DoubleLootAbilityContext;
import org.bukkit.block.Block;
import org.bukkit.block.data.Ageable;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.entity.EntityDeathEvent;

import java.util.HashMap;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@MLPListener
public class CustomLootListener implements Listener {

    private final CustomLootActionManager lootActionManager = INSTANCE.getCustomLootActionManager();
    private final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();
    private final CustomActionManager actionManager = INSTANCE.getCustomActionManager();

    @EventHandler(ignoreCancelled = true, priority = EventPriority.HIGHEST)
    public void onBreak(BlockBreakEvent event) {
        final Block block = event.getBlock();
        final String name = block.getType().name();
        final Player player = event.getPlayer();
        this.fireLoot(player, LootActionType.MINING, name);

        if (block.getBlockData() instanceof Ageable ageable && ageable.getAge() != ageable.getMaximumAge()) return;

        this.fireLoot(player, LootActionType.FARMING, name);
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.HIGHEST)
    public void onEntityKill(EntityDeathEvent event) {
        if (!(event.getEntity().getKiller() instanceof Player killer)) return;

        this.fireLoot(killer, LootActionType.SLAYING, event.getEntity().getType().name());
    }

    private void fireLoot(Player player, LootActionType actionType, String name) {
        final CustomLootAction action = this.lootActionManager.get(actionType);
        if (action == null) return;

        final LootTable lootTable = action.lootTable().get(name);
        if (lootTable == null) return;

        final MLPPlayer mlpPlayer = this.playerManager.getFromCache(player.getUniqueId());
        final CustomLootActionFireEvent event = new CustomLootActionFireEvent(mlpPlayer, actionType, name, lootTable);

        event.callEvent();

        final PlayerPetInstance petInstance = mlpPlayer.getSpawnedPet();
        if (petInstance != null) {
            final var context = new DoubleLootAbilityContext(petInstance, event);
            PetSkinAbilities.DOUBLE_LOOT.handle(context);
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onCustomLoot(CustomLootActionFireEvent event) {
        final PlayerActionContext context = new PlayerActionContext(event.getPlayer());

        this.actionManager.runAction(
                context,
                event.getLootTable().weightedTable().next().actions(),
                new HashMap<>()
        );
    }
}
