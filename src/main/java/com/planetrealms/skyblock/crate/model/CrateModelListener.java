package com.planetrealms.skyblock.crate.model;

import com.planetrealms.protocol.annotation.PRListener;
import com.planetrealms.skyblock.crate.config.CrateConfig;
import com.planetrealms.skyblock.crate.gui.CrateOpenGUI;
import com.ticxo.modelengine.api.events.BaseEntityInteractEvent;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.jetbrains.annotations.NotNullByDefault;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@NotNullByDefault
@PRListener
public class CrateModelListener implements Listener {

    @EventHandler(ignoreCancelled = true, priority = EventPriority.HIGH)
    private void onInteract(BaseEntityInteractEvent event) {
        final CrateConfig crate = INSTANCE.getCrateModelManager().getCrate(event.getModel());
        if (crate != null)
            new CrateOpenGUI(crate, event.getPlayer()).show(event.getPlayer());
    }

}
