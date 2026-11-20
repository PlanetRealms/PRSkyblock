package com.planetrealms.skyblock.crate;

import com.planetrealms.protocol.annotation.PRListener;
import com.planetrealms.skyblock.crate.config.CrateConfig;
import com.planetrealms.skyblock.crate.gui.CrateOpenGUI;
import org.bukkit.entity.Interaction;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.jetbrains.annotations.NotNullByDefault;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@NotNullByDefault
@PRListener
public class CrateInteractListener implements Listener {

    @EventHandler(ignoreCancelled = true, priority = EventPriority.HIGH)
    private void onInteract(PlayerInteractEntityEvent event) {
        if (event.getHand() != EquipmentSlot.HAND)
            return;

        if (!(event.getRightClicked() instanceof Interaction interaction))
            return;

        final CrateConfig crate = INSTANCE.getCrateModelManager().getCrate(interaction);
        if (crate == null)
            return;

        event.setCancelled(true);
        new CrateOpenGUI(crate, event.getPlayer()).show(event.getPlayer());
    }

    @EventHandler(priority = EventPriority.LOWEST)
    private void onQuit(PlayerQuitEvent event) {
        CrateOpeningService.finishPendingOpening(event.getPlayer().getUniqueId());
    }
}
