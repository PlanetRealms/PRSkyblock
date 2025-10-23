package gg.mylittleplanet.skyblock.player.listener;

import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.skyblock.annotation.MLPListener;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import gg.mylittleplanet.skyblock.player.pet.PlayerPetInstance;
import gg.mylittleplanet.skyblock.player.pet.skin.ability.PetSkinAbilities;
import gg.mylittleplanet.skyblock.player.pet.skin.ability.impl.grid_mine.GridMineAbilityContext;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.metadata.FixedMetadataValue;

import java.util.HashSet;

@MLPListener
public class PlayerBlockBreakEvent implements Listener {
    private final MLPPlayerManager playerManager = MLPSkyblock.INSTANCE.getPlayerManager();

    @EventHandler(ignoreCancelled = true)
    private void onBlockBreak(BlockBreakEvent event) {
        final Player player = event.getPlayer();
        final MLPPlayer mlpPlayer = playerManager.getFromCache(player.getUniqueId());
        final Block block = event.getBlock();

        final PlayerPetInstance petInstance = mlpPlayer.getSpawnedPet();
        if (petInstance != null && !block.hasMetadata("grid_mine")) {
            final var context = new GridMineAbilityContext(petInstance, block, new HashSet<>());
            PetSkinAbilities.GRID_MINE.handle(context);
            final ItemStack tool = player.getInventory().getItemInMainHand();
            System.out.println("TO BREAK = " + context.getBlocksToBreak().size());
            context.getBlocksToBreak().forEach(b -> {
                // technically would be better to call the event for compatibility with other plugins
                // but as long as we don't need it, this saved a ton of performance
                // If this is ever uncommented, do note that you need to check if the block in this event
                // was already called by this to avoid stacking events infinitely
                b.setMetadata("grid_mine", new FixedMetadataValue(MLPSkyblock.INSTANCE, true));
                if (new BlockBreakEvent(b, player).callEvent())
                    b.breakNaturally(tool, true, true);

                b.removeMetadata("grid_mine", MLPSkyblock.INSTANCE);
            });
        }
    }

//    protected void setBlockTypeUsingNMS(@NotNull Block block, @NotNull Material material) {
//        final ServerLevel level = ((CraftWorld) block.getWorld()).getHandle();
//        final BlockPos pos = new BlockPos(block.getX(), block.getY(), block.getZ());
//        final BlockState blockState = CraftMagicNumbers.getBlock(material).defaultBlockState();
//        level.setBlockAndUpdate(pos, blockState);
//    }
}
