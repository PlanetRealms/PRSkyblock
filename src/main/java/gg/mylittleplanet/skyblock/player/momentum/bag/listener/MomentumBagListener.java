package gg.mylittleplanet.skyblock.player.momentum.bag.listener;

import gg.mylittleplanet.skyblock.annotation.MLPListener;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import gg.mylittleplanet.skyblock.player.momentum.bag.MomentumBag;
import gg.mylittleplanet.skyblock.player.momentum.bag.MomentumBagManager;
import gg.mylittleplanet.skyblock.player.momentum.bag.gui.MomentumBagPreviewGUI;
import gg.mylittleplanet.skyblock.player.momentum.bag.pdc.MomentumBagPDC;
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
public class MomentumBagListener implements Listener {

    private final MomentumBagManager momentumBagManager = INSTANCE.getMomentumBagManager();
    private final MLPPlayerManager playerManager = INSTANCE.getPlayerManager();

    // do not ignoreCancelled because it's cancelled when it's AIR interaction
    @EventHandler(priority = EventPriority.HIGH)
    public void onMomentumBagClick(PlayerInteractEvent event) {
        if (!event.hasItem()) return;
        if (event.getHand() == EquipmentSlot.OFF_HAND) return;

        final ItemStack itemStack = event.getItem();
        final ItemMeta itemMeta = itemStack.getItemMeta();

        final MomentumBagPDC pdc = MomentumBagPDC.INSTANCE;
        if (!pdc.has(itemMeta)) return;

        final String bagId = pdc.getString(itemMeta);
        final MomentumBag bag = this.momentumBagManager.get(bagId);
        if (bag == null) return;

        event.setCancelled(true);
        final Player player = event.getPlayer();
        if (event.getAction().isLeftClick()) {
            new MomentumBagPreviewGUI(bag).show(player);
            return;
        }

        final MLPPlayer mlpPlayer = this.playerManager.getFromCache(player.getUniqueId());

        bag.redeem(mlpPlayer);

        itemStack.setAmount(itemStack.getAmount() - 1);
    }
}
