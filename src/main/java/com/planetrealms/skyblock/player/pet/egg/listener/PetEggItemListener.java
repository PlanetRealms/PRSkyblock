package com.planetrealms.skyblock.player.pet.egg.listener;

import com.planetrealms.protocol.annotation.PRListener;
import com.planetrealms.skyblock.player.PRPlayer;
import com.planetrealms.skyblock.player.pet.config.PetConfig;
import com.planetrealms.skyblock.player.pet.egg.PetEggItemPDC;
import com.planetrealms.skyblock.player.pet.egg.gui.PlayerPetEggSlotsGUI;
import com.planetrealms.toolkit.task.Tasks;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

/**
 * Egg items are GUI tokens, not blocks or placeable ModelEngine entities.
 */
@PRListener
public class PetEggItemListener implements Listener {
    private boolean isEgg(ItemStack item) {
        if (item == null) return false;
        final ItemMeta meta = item.getItemMeta();
        if (meta == null) return false;
        final String tier = PetEggItemPDC.INSTANCE.getString(meta);
        return tier != null && PetConfig.Egg.TIERS.get().containsKey(tier);
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onInteract(PlayerInteractEvent event) {
        if (event.getHand() != EquipmentSlot.HAND || !event.getAction().isRightClick()) return;
        if (!this.isEgg(event.getItem())) return;
        event.setCancelled(true);

        final Player player = event.getPlayer();
        final PRPlayer prPlayer = INSTANCE.getPlayerManager().getFromCache(player.getUniqueId());
        if (prPlayer == null) return;

        // Open outside the interact event to avoid inventory transitions during a block click.
        INSTANCE.getTaskScheduler().schedule(Tasks.sync(INSTANCE, ctx -> {
            if (player.isOnline())
                new PlayerPetEggSlotsGUI(prPlayer, player).show(player);
        }));
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = false)
    public void onPlace(BlockPlaceEvent event) {
        if (this.isEgg(event.getItemInHand())) event.setCancelled(true);
    }
}
