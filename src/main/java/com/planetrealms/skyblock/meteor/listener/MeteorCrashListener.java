package com.planetrealms.skyblock.meteor.listener;

import com.planetrealms.protocol.annotation.PRListener;
import com.planetrealms.skyblock.meteor.Meteor;
import com.planetrealms.skyblock.meteor.MeteorManager;
import com.planetrealms.skyblock.meteor.pdc.MeteorPDC;
import com.planetrealms.skyblock.meteor.type.MeteorType;
import com.planetrealms.skyblock.meteor.type.MeteorTypeManager;
import com.planetrealms.toolkit.task.Tasks;
import org.bukkit.block.Block;
import org.bukkit.entity.FallingBlock;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityChangeBlockEvent;
import org.bukkit.event.entity.EntityDropItemEvent;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@PRListener
public class MeteorCrashListener implements Listener {

    private final MeteorTypeManager meteorTypeManager = INSTANCE.getMeteorTypeManager();
    private final MeteorManager meteorManager = INSTANCE.getMeteorManager();

    @EventHandler(ignoreCancelled = true)
    public void onCrash(EntityChangeBlockEvent event) {
        if (!(event.getEntity() instanceof FallingBlock fallingBlock)) return;
        if (!MeteorPDC.TYPE.has(fallingBlock)) return;

        if (MeteorPDC.ORIGIN.has(fallingBlock))
            this.createMeteor(fallingBlock, fallingBlock.getLocation().getBlock());

        event.setCancelled(true);
        fallingBlock.remove();
    }

    @EventHandler(ignoreCancelled = true)
    public void onBrokenFallingBlock(EntityDropItemEvent event) {
        if (!(event.getEntity() instanceof FallingBlock fallingBlock)) return;
        if (!MeteorPDC.TYPE.has(fallingBlock)) return;

        event.setCancelled(true);
        if (MeteorPDC.ORIGIN.has(fallingBlock))
            this.createMeteor(fallingBlock, fallingBlock.getLocation().getBlock());
    }

    private void createMeteor(FallingBlock fallingBlock, Block block) {
        final MeteorType meteorType = this.meteorTypeManager.get(MeteorPDC.TYPE.getString(fallingBlock));
        INSTANCE.getTaskScheduler().schedule(Tasks.sync(INSTANCE, ctx -> {
            final Meteor meteor = Meteor.createMeteor(block.getLocation(), meteorType);
            this.meteorManager.add(meteor.getMeteorId(), meteor);
        }));
    }
}
