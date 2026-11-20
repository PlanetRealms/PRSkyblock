package com.planetrealms.skyblock.player.pet.listener;

import com.planetrealms.commons.utils.ColorUtils;
import com.planetrealms.protocol.annotation.PRListener;
import com.planetrealms.skyblock.config.PRMessages;
import com.planetrealms.skyblock.player.pet.egg.PetEggItemPDC;
import org.bukkit.event.Event;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.Nullable;

@PRListener
public class PetEggListener implements Listener {
    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    private void onInventoryRightClick(InventoryClickEvent event) {
        if (event.getClick() != ClickType.RIGHT || event.getView().getType() != InventoryType.CRAFTING) return;
        if (event.getClickedInventory() != event.getView().getBottomInventory()) return;
        if (!this.isPetEgg(event.getCurrentItem())) return;

        event.getWhoClicked().sendMessage(ColorUtils.color(PRMessages.PLAYER_PET_EGG_VISIT_NPC.get()));
    }

    @EventHandler(priority = EventPriority.HIGH)
    private void onHeldEggRightClick(PlayerInteractEvent event) {
        if (!event.getAction().isRightClick() || event.getHand() != EquipmentSlot.HAND) return;
        if (!this.isPetEgg(event.getItem())) return;

        event.setUseItemInHand(Event.Result.DENY);
        event.getPlayer().sendMessage(ColorUtils.color(PRMessages.PLAYER_PET_EGG_VISIT_NPC.get()));
    }

    private boolean isPetEgg(@Nullable ItemStack item) {
        return item != null && item.hasItemMeta() && PetEggItemPDC.INSTANCE.has(item.getItemMeta());
    }
}
