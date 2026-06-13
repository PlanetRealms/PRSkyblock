package com.planetrealms.skyblock.booster.listener;

import com.planetrealms.commons.utils.ColorUtils;
import com.planetrealms.commons.utils.NumberUtils;
import com.planetrealms.protocol.annotation.PRListener;
import com.planetrealms.skyblock.booster.BoosterManager;
import com.planetrealms.skyblock.booster.item.BoosterItem;
import com.planetrealms.skyblock.booster.item.BoosterItemPDC;
import com.planetrealms.skyblock.config.PRMessages;
import com.planetrealms.commons.utils.EnumUtils;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@PRListener
public class BoosterItemListener implements Listener {
    private final BoosterManager boosterManager = INSTANCE.getBoosterManager();

    @EventHandler(priority = EventPriority.HIGH)
    private void onBoosterItemInteract(PlayerInteractEvent event) {
        if (event.getHand() == EquipmentSlot.OFF_HAND) return;
        if (!event.getAction().isRightClick()) return;

        final Player player = event.getPlayer();
        final ItemStack itemStack = player.getInventory().getItemInMainHand();
        if (!itemStack.hasItemMeta()) return;

        final ItemMeta itemMeta = itemStack.getItemMeta();
        if (!BoosterItemPDC.INSTANCE.has(itemMeta)) return;

        final BoosterItem boosterItem = (BoosterItem) BoosterItemPDC.INSTANCE.get(itemMeta);
        if (boosterItem == null) return;

        event.setCancelled(true);

        // TODO add more targets for physical boosters in the future
        switch (boosterItem.getTarget()) {
            case PLANET -> this.boosterManager.addPlanetBooster(player.getUniqueId(), boosterItem);
            case PLAYER -> this.boosterManager.addBooster(player.getUniqueId(), boosterItem);
        }
        
        itemStack.setAmount(itemStack.getAmount() - 1);

        player.sendMessage(ColorUtils.color(
                PRMessages.REDEEMED_PHYSICAL_BOOSTER.get(),
                Placeholder.parsed("type", EnumUtils.getFancyName(boosterItem.getType())),
                Placeholder.parsed("multiplier", NumberUtils.roundBy(boosterItem.getMultiplier(), 2) + "")
        ));
    }
}
