package gg.mylittleplanet.skyblock.meteor.listener;

import gg.mylittleplanet.skyblock.annotation.MLPListener;
import gg.mylittleplanet.skyblock.meteor.Meteor;
import gg.mylittleplanet.skyblock.meteor.MeteorManager;
import gg.mylittleplanet.skyblock.meteor.pdc.MeteorPDC;
import gg.mylittleplanet.skyblock.meteor.type.MeteorType;
import gg.mylittleplanet.skyblock.meteor.type.MeteorTypeManager;
import gg.mylittleplanet.toolkit.task.Tasks;
import org.bukkit.block.Block;
import org.bukkit.entity.FallingBlock;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityChangeBlockEvent;
import org.bukkit.event.entity.EntityDropItemEvent;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@MLPListener
public class MeteorCrashListener implements Listener {

    private final MeteorTypeManager meteorTypeManager = INSTANCE.getMeteorTypeManager();
    private final MeteorManager meteorManager = INSTANCE.getMeteorManager();

    @EventHandler(ignoreCancelled = true)
    public void onCrash(EntityChangeBlockEvent event) {
        if (!(event.getEntity() instanceof FallingBlock fallingBlock)) return;
        if (!MeteorPDC.TYPE.has(fallingBlock)) return;

        if (MeteorPDC.ORIGIN.has(fallingBlock))
            createMeteor(fallingBlock, fallingBlock.getLocation().getBlock());

        event.setCancelled(true);
        fallingBlock.remove();
    }

    @EventHandler(ignoreCancelled = true)
    public void onBrokenFallingBlock(EntityDropItemEvent event) {
        if (!(event.getEntity() instanceof FallingBlock fallingBlock)) return;
        if (!MeteorPDC.TYPE.has(fallingBlock)) return;

        event.setCancelled(true);
        if (MeteorPDC.ORIGIN.has(fallingBlock))
            createMeteor(fallingBlock, fallingBlock.getLocation().getBlock());
    }

    private void createMeteor(FallingBlock fallingBlock, Block block) {
        System.out.println("Is this even fired?");
        final MeteorType meteorType = this.meteorTypeManager.get(MeteorPDC.TYPE.getString(fallingBlock));
        INSTANCE.getTaskScheduler().schedule(Tasks.sync(INSTANCE, ctx -> {
            final Meteor meteor = Meteor.createMeteor(block.getLocation(), meteorType);
            this.meteorManager.add(meteor.getMeteorId(), meteor);
        }));
    }
}
