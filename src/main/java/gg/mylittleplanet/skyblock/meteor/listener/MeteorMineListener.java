package gg.mylittleplanet.skyblock.meteor.listener;

import gg.mylittleplanet.commons.utils.ColorUtils;
import gg.mylittleplanet.customblockdata.CustomBlockData;
import gg.mylittleplanet.morepersistentdatatypes.DataType;
import gg.mylittleplanet.skyblock.annotation.MLPListener;
import gg.mylittleplanet.skyblock.block.BlockBreakHandler;
import gg.mylittleplanet.skyblock.config.MLPMessages;
import gg.mylittleplanet.skyblock.config.MLPSounds;
import gg.mylittleplanet.skyblock.meteor.Meteor;
import gg.mylittleplanet.skyblock.meteor.MeteorManager;
import gg.mylittleplanet.skyblock.meteor.config.MeteorConfig;
import gg.mylittleplanet.skyblock.meteor.loot.LuckyBlockPDC;
import gg.mylittleplanet.skyblock.meteor.pdc.MeteorPDC;
import gg.mylittleplanet.toolkit.task.Tasks;
import org.bukkit.NamespacedKey;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.persistence.PersistentDataType;

import static gg.mylittleplanet.skyblock.MLPSkyblock.INSTANCE;

@MLPListener
public class MeteorMineListener implements Listener {

    private final MLPSounds sounds = INSTANCE.getSounds();
    private final MeteorManager meteorManager = INSTANCE.getMeteorManager();

    {
        BlockBreakHandler.registerInternalHandler(EventPriority.HIGH, this::onMine);
    }

    @EventHandler(ignoreCancelled = true, priority = EventPriority.HIGH)
    public void onMine(BlockBreakEvent event) {
        final Block block = event.getBlock();
        if (block.hasMetadata("blockbreakevent-ignore")) return;

        final Player player = event.getPlayer();
        if (!MeteorConfig.METEOR_WORLD.get().equals(block.getWorld().getName())) return;

        final CustomBlockData customBlockData = new CustomBlockData(block, INSTANCE);
        final NamespacedKey key = MeteorPDC.ID.getNamespace();
        if (!customBlockData.has(key)) return;

        final Meteor meteor = this.meteorManager.get(customBlockData.get(key, DataType.UUID));
        if (meteor == null) return;

        if (meteor.getLuckyBlocksLeft() <= 0) return;

        final double luckyChance = meteor.getMeteorType().blocks().get(block.getType()).luckyBlockChance() / 100;
        if (Math.random() > luckyChance) return;

        INSTANCE.getTaskScheduler().schedule(Tasks.sync(INSTANCE, ctx -> {
            block.setType(MeteorConfig.LUCKY_BLOCK.get());
            customBlockData.remove(key);
            customBlockData.set(LuckyBlockPDC.INSTANCE.getNamespace(), PersistentDataType.BOOLEAN, true);
            player.sendMessage(ColorUtils.color(MLPMessages.FOUND_LUCKY_BLOCK.get()));
            this.sounds.get("found-lucky-block").play(player);
            meteor.setLuckyBlocksLeft(meteor.getLuckyBlocksLeft() - 1);
        }));
    }
}
