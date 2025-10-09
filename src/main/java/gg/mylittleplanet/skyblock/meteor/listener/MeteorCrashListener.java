package gg.mylittleplanet.skyblock.meteor.listener;

import gg.mylittleplanet.skyblock.annotation.MLPListener;
import gg.mylittleplanet.skyblock.meteor.pdc.MeteorPDC;
import org.bukkit.entity.FallingBlock;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityChangeBlockEvent;

@MLPListener
public class MeteorCrashListener implements Listener {

    @EventHandler
    public void onCrash(EntityChangeBlockEvent event) {
        if (!(event.getEntity() instanceof FallingBlock fallingBlock)) return;
        if (!MeteorPDC.INSTANCE.has(fallingBlock)) return;

        fallingBlock.getWorld().createExplosion(fallingBlock.getLocation(), 1, false, false);
        // FIXME add block tracker
    }
}
