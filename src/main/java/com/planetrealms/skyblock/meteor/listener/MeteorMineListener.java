package com.planetrealms.skyblock.meteor.listener;

import com.planetrealms.commons.utils.ColorUtils;
import com.planetrealms.customblockdata.CustomBlockData;
import com.planetrealms.morepersistentdatatypes.DataType;
import com.planetrealms.protocol.sound.PRSounds;
import com.planetrealms.protocol.annotation.PRListener;
import com.planetrealms.skyblock.block.BlockBreakHandler;
import com.planetrealms.skyblock.config.PRMessages;
import com.planetrealms.skyblock.meteor.Meteor;
import com.planetrealms.skyblock.meteor.MeteorManager;
import com.planetrealms.skyblock.meteor.config.MeteorConfig;
import com.planetrealms.skyblock.meteor.loot.LuckyBlockPDC;
import com.planetrealms.skyblock.meteor.pdc.MeteorPDC;
import com.planetrealms.toolkit.task.Tasks;
import org.bukkit.NamespacedKey;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.persistence.PersistentDataType;

import static com.planetrealms.skyblock.PRSkyblock.INSTANCE;

@PRListener
public class MeteorMineListener implements Listener {

    private final PRSounds sounds = INSTANCE.getSounds();
    private final MeteorManager meteorManager = INSTANCE.getMeteorManager();

    {
        BlockBreakHandler.registerInternalHandler(EventPriority.HIGH, this::onMine);
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.HIGH)
    public void onMine(BlockBreakEvent event) {
        final Block block = event.getBlock();

        final Player player = event.getPlayer();
        if (!MeteorConfig.METEOR_WORLD.get().equals(block.getWorld().getName())) return;

        final CustomBlockData customBlockData = new CustomBlockData(block, INSTANCE);
        final NamespacedKey key = MeteorPDC.ID.getNamespace();
        if (!customBlockData.has(key)) return;

        final Meteor meteor = this.meteorManager.get(customBlockData.get(key, DataType.UUID));
        if (meteor == null) return;

        meteor.addBlockMined(player);

        if (meteor.getLuckyBlocksLeft() <= 0) return;

        final double luckyChance = meteor.getMeteorType().blocks().get(block.getType()).luckyBlockChance() / 100;
        if (Math.random() > luckyChance) return;

        INSTANCE.getTaskScheduler().schedule(Tasks.sync(INSTANCE, ctx -> {
            block.setType(MeteorConfig.LUCKY_BLOCK.get());
            customBlockData.remove(key);
            customBlockData.set(LuckyBlockPDC.INSTANCE.getNamespace(), PersistentDataType.BOOLEAN, true);
            player.sendMessage(ColorUtils.color(PRMessages.FOUND_LUCKY_BLOCK.get()));
            this.sounds.get("found-lucky-block").play(player);
            meteor.setLuckyBlocksLeft(meteor.getLuckyBlocksLeft() - 1);
        }));
    }
}
