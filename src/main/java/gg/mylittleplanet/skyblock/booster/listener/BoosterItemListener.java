package gg.mylittleplanet.skyblock.booster.listener;

import gg.mylittleplanet.commons.utils.ColorUtils;
import gg.mylittleplanet.commons.utils.NumberUtils;
import gg.mylittleplanet.protocol.annotation.MLPListener;
import gg.mylittleplanet.skyblock.booster.BoosterManager;
import gg.mylittleplanet.skyblock.booster.item.BoosterItem;
import gg.mylittleplanet.skyblock.booster.item.BoosterItemPDC;
import gg.mylittleplanet.skyblock.config.MLPMessages;
import gg.mylittleplanet.commons.utils.EnumUtils;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@MLPListener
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
                MLPMessages.REDEEMED_PHYSICAL_BOOSTER.get(),
                Placeholder.parsed("type", EnumUtils.getFancyName(boosterItem.getType())),
                Placeholder.parsed("multiplier", NumberUtils.roundBy(boosterItem.getMultiplier(), 2) + "")
        ));
    }
}
