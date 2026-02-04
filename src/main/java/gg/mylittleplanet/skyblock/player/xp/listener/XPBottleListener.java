package gg.mylittleplanet.skyblock.player.xp.listener;

import gg.mylittleplanet.commons.utils.ColorUtils;
import gg.mylittleplanet.protocol.annotation.MLPListener;
import gg.mylittleplanet.skyblock.config.MLPMessages;
import gg.mylittleplanet.skyblock.player.xp.pdc.XPBottlePDC;
import gg.mylittleplanet.toolkit.utils.ExperienceUtils;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

@MLPListener
public class XPBottleListener implements Listener {

    // do not ignoreCancelled because it's cancelled when it's AIR interaction
    @EventHandler(priority = EventPriority.HIGH)
    public void onXPBottleClick(PlayerInteractEvent event) {
        if (!event.hasItem()) return;
        if (event.getHand() == EquipmentSlot.OFF_HAND) return;
        if (event.getAction().isLeftClick()) return;

        final ItemStack itemStack = event.getItem();
        final ItemMeta itemMeta = itemStack.getItemMeta();

        final XPBottlePDC pdc = XPBottlePDC.INSTANCE;
        if (!pdc.has(itemMeta)) return;

        final Player player = event.getPlayer();
        event.setCancelled(true);

        final int xpStored = pdc.getInt(itemMeta);
        itemStack.setAmount(itemStack.getAmount() - 1);
        ExperienceUtils.changeExp(player, xpStored);
        player.sendMessage(ColorUtils.color(
                MLPMessages.XP_BOTTLE_REDEEMED.get(),
                Placeholder.parsed("xp", xpStored + "")
        ));
    }
}
