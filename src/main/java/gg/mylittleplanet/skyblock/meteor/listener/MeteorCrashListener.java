package gg.mylittleplanet.skyblock.meteor.listener;

import gg.mylittleplanet.customblockdata.CustomBlockData;
import gg.mylittleplanet.skyblock.annotation.MLPListener;
import gg.mylittleplanet.skyblock.meteor.pdc.MeteorPDC;
import gg.mylittleplanet.toolkit.task.Tasks;
import org.bukkit.entity.FallingBlock;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityChangeBlockEvent;
import org.bukkit.persistence.PersistentDataType;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@MLPListener
public class MeteorCrashListener implements Listener {

    @EventHandler(ignoreCancelled = true)
    public void onCrash(EntityChangeBlockEvent event) {
        if (!(event.getEntity() instanceof FallingBlock fallingBlock)) return;
        if (!MeteorPDC.INSTANCE.has(fallingBlock)) return;

        fallingBlock.getWorld().createExplosion(fallingBlock.getLocation(), 1, false, false);

        INSTANCE.getTaskScheduler().schedule(Tasks.sync(INSTANCE, ctx -> {
            final CustomBlockData data = new CustomBlockData(event.getBlock(), INSTANCE);
            System.out.println(event.getBlock());
            data.set(MeteorPDC.INSTANCE.getNamespace(), PersistentDataType.STRING, MeteorPDC.INSTANCE.getString(fallingBlock));
        }));

    }
}
