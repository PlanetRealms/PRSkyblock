package gg.mylittleplanet.skyblock.player.listener;

import gg.mylittleplanet.skyblock.MLPSkyblock;
import gg.mylittleplanet.skyblock.annotation.MLPListener;
import gg.mylittleplanet.skyblock.player.MLPPlayer;
import gg.mylittleplanet.skyblock.player.MLPPlayerManager;
import gg.mylittleplanet.skyblock.player.pet.PlayerPetInstance;
import gg.mylittleplanet.skyblock.player.pet.skin.ability.PetSkinAbilities;
import gg.mylittleplanet.skyblock.player.pet.skin.ability.impl.grid_mine.GridMineAbilityContext;
import gg.mylittleplanet.skyblock.player.pet.skin.ability.impl.smelt.SmeltAbilityContext;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import org.bukkit.GameMode;
import org.bukkit.block.Block;
import org.bukkit.craftbukkit.CraftWorld;
import org.bukkit.craftbukkit.entity.CraftPlayer;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.metadata.FixedMetadataValue;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.HashSet;

@MLPListener
public class PlayerBlockBreakListener implements Listener {
    private final MLPPlayerManager playerManager = MLPSkyblock.INSTANCE.getPlayerManager();

    @EventHandler(ignoreCancelled = true)
    private void onBlockBreak(BlockBreakEvent event) {
        final Player player = event.getPlayer();
        final MLPPlayer mlpPlayer = playerManager.getFromCache(player.getUniqueId());
        final Block block = event.getBlock();
        final ItemStack tool = player.getInventory().getItemInMainHand();

        final PlayerPetInstance petInstance = mlpPlayer.getSpawnedPet();
        if (petInstance != null) {
            if (event.isDropItems() && player.getGameMode() != GameMode.CREATIVE) {
                final var smeltContext = new SmeltAbilityContext(petInstance, block.getDrops(tool, player), new ArrayList<>());
                final boolean executed = !PetSkinAbilities.SMELT.handle(smeltContext).isEmpty();

                if (executed) {
                    final var newDrops = smeltContext.getProcessedDrops();

                    event.setDropItems(false);
                    newDrops.forEach(drop ->
                            block.getWorld().dropItemNaturally(block.getLocation().add(0.5, 0.5, 0.5), drop)
                    );
                }
            }

            if (!block.hasMetadata("blockbreakevent-ignore")) {
                final var context = new GridMineAbilityContext(petInstance, block, new HashSet<>());
                PetSkinAbilities.GRID_MINE.handle(context);
                context.getBlocksToBreak().forEach(b -> {
                    b.setMetadata("blockbreakevent-ignore", new FixedMetadataValue(MLPSkyblock.INSTANCE, true));

                    final var newEvent = new BlockBreakEvent(b, player);
                    if (newEvent.callEvent()) {
                        final boolean dropItems = newEvent.isDropItems() && player.getGameMode() != GameMode.CREATIVE;
                        this.destroyBlockUsingNMS(player, b, dropItems);
                    }

                    b.removeMetadata("blockbreakevent-ignore", MLPSkyblock.INSTANCE);
                });
            }
        }
    }

    protected void destroyBlockUsingNMS(@NotNull Player player, @NotNull Block block, boolean dropBlock) {
        final ServerLevel level = ((CraftWorld) block.getWorld()).getHandle();
        final BlockPos pos = new BlockPos(block.getX(), block.getY(), block.getZ());
        level.destroyBlock(pos, dropBlock, ((CraftPlayer) player).getHandle());
    }

//    private int getExpToDrop(@NotNull Block block, @NotNull ItemStack tool) {
//        final ServerLevel level = ((CraftWorld) block.getWorld()).getHandle();
//        final BlockPos pos = new BlockPos(block.getX(), block.getY(), block.getZ());
//        final net.minecraft.world.level.block.Block nmsBlock = level.getBlockIfLoaded(pos);
//        final net.minecraft.world.item.ItemStack nmsTool = CraftItemStack.asNMSCopy(tool);
//        System.out.println("BLOCK = " + nmsBlock);
//        System.out.println("TYPE = " + nmsBlock.defaultBlockState().getBlock().asItem().getName().getString());
//        return nmsBlock.getExpDrop(nmsBlock.defaultBlockState(), level, pos, nmsTool, true);
//    }
}
