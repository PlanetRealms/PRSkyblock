package gg.mylittleplanet.skyblock.block;

import lombok.experimental.UtilityClass;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.BeehiveBlock;
import net.minecraft.world.level.block.CommandBlock;
import net.minecraft.world.level.block.GameMasterBlock;
import net.minecraft.world.level.block.entity.BeehiveBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.data.BlockData;
import org.bukkit.craftbukkit.CraftWorld;
import org.bukkit.craftbukkit.block.CraftBlock;
import org.bukkit.craftbukkit.block.data.CraftBlockData;
import org.bukkit.craftbukkit.entity.CraftPlayer;
import org.bukkit.craftbukkit.event.CraftEventFactory;
import org.bukkit.craftbukkit.inventory.CraftItemStack;
import org.bukkit.craftbukkit.util.CraftMagicNumbers;
import org.bukkit.entity.Player;
import org.bukkit.event.block.BlockBreakEvent;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

@UtilityClass
public class NMSBlock {

//    public static boolean destroyBlock(@NotNull Player player, @NotNull Block block, boolean dropBlock) {
//        final ServerLevel level = ((CraftWorld) block.getWorld()).getHandle();
//        final BlockPos pos = new BlockPos(block.getX(), block.getY(), block.getZ());
//        return level.destroyBlock(pos, dropBlock, ((CraftPlayer) player).getHandle());
//    }

    public static void setBlockInstantly(@NotNull Block block, @NotNull Material material) {
        final ServerLevel level = ((CraftWorld) block.getWorld()).getHandle();
        final BlockPos pos = new BlockPos(block.getX(), block.getY(), block.getZ());
        final BlockState blockState = CraftMagicNumbers.getBlock(material).defaultBlockState();
        level.setBlockAndUpdate(pos, blockState);
    }


    public static void setBlockInstantly(@NotNull Block block, @NotNull BlockData blockData) {
        final ServerLevel level = ((CraftWorld) block.getWorld()).getHandle();
        final BlockPos pos = new BlockPos(block.getX(), block.getY(), block.getZ());
        final BlockState blockState = ((CraftBlockData) blockData).getState();
        level.setBlockAndUpdate(pos, blockState);
    }

    public static boolean destroyBlock(@NotNull Player bPlayer,
                                       @NotNull Block bBlock,
                                       @NotNull Consumer<@NotNull BlockBreakEvent> eventConsumer) {
        final ServerLevel level = ((CraftWorld) bBlock.getWorld()).getHandle();
        final BlockPos pos = new BlockPos(bBlock.getX(), bBlock.getY(), bBlock.getZ());
        final ServerPlayer player = ((CraftPlayer) bPlayer).getHandle();

        BlockState blockState = level.getBlockState(pos);
        Block bblock = CraftBlock.at(level, pos);
        GameType gameModeForPlayer = player.gameMode.getGameModeForPlayer();

        boolean canAttackBlock = !player.getMainHandItem().getItem().canAttackBlock(blockState, level, pos, player);
        BlockBreakEvent event = new BlockBreakEvent(bblock, bPlayer);
        event.setCancelled(canAttackBlock);
        BlockState updatedBlockState = level.getBlockState(pos);
        net.minecraft.world.level.block.Block block = updatedBlockState.getBlock();
        if (!event.isCancelled() && !gameModeForPlayer.isCreative() && player.hasCorrectToolForDrops(block.defaultBlockState())) {
            ItemStack itemInHand = player.getItemBySlot(EquipmentSlot.MAINHAND);
            event.setExpToDrop(block.getExpDrop(updatedBlockState, level, pos, itemInHand, true));
        }

        eventConsumer.accept(event);

        if (event.isCancelled()) {
            if (canAttackBlock) {
                return false;
            }

            if (!player.gameMode.captureSentBlockEntities) {
                BlockEntity blockEntity = level.getBlockEntity(pos);
                if (blockEntity != null) {
                    player.connection.send(blockEntity.getUpdatePacket());
                }
            } else {
                player.gameMode.capturedBlockEntity = true;
            }

            return false;
        }

        blockState = level.getBlockState(pos);
        if (blockState.isAir()) {
            return false;
        } else {
            BlockEntity blockEntity = level.getBlockEntity(pos);
            net.minecraft.world.level.block.Block block2 = blockState.getBlock();
            if (!(block2 instanceof GameMasterBlock) || player.canUseGameMasterBlocks() || block2 instanceof CommandBlock && player.isCreative() && player.getBukkitEntity().hasPermission("minecraft.commandblock")) {
                if (player.blockActionRestricted(level, pos, gameModeForPlayer)) {
                    return false;
                } else {
                    org.bukkit.block.BlockState state = bblock.getState();
                    level.captureDrops = new ArrayList();
                    BlockState blockState1 = block2.playerWillDestroy(level, pos, blockState, player);
                    boolean flag = level.removeBlock(pos, false);
                    if (flag) {
                        block2.destroy(level, pos, blockState1);
                    }

                    ItemStack mainHandStack = null;
                    boolean isCorrectTool = false;
                    if (!gameModeForPlayer.isCreative()) {
                        ItemStack mainHandItem = player.getMainHandItem();
                        ItemStack itemStack = mainHandItem.copy();
                        boolean hasCorrectToolForDrops = player.hasCorrectToolForDrops(blockState1);
                        mainHandStack = itemStack;
                        isCorrectTool = hasCorrectToolForDrops;
                        mainHandItem.mineBlock(level, blockState1, pos, player);
                        if (flag && hasCorrectToolForDrops) {
                            block2.playerDestroy(level, player, pos, blockState1, blockEntity, itemStack, event.isDropItems(), false);
                        }
                    }

                    List<ItemEntity> itemsToDrop = level.captureDrops;
                    level.captureDrops = null;
                    if (event.isDropItems()) {
                        CraftEventFactory.handleBlockDropItemEvent(bblock, state, player, itemsToDrop);
                    }

                    if (flag) {
                        blockState.getBlock().popExperience(level, pos, event.getExpToDrop(), player);
                    }

                    if (mainHandStack != null && flag && isCorrectTool && event.isDropItems() && block2 instanceof BeehiveBlock && blockEntity instanceof BeehiveBlockEntity) {
                        BeehiveBlockEntity beehiveBlockEntity = (BeehiveBlockEntity) blockEntity;
                        CriteriaTriggers.BEE_NEST_DESTROYED.trigger(player, blockState, mainHandStack, beehiveBlockEntity.getOccupantCount());
                    }

                    return true;
                }
            } else {
                level.sendBlockUpdated(pos, blockState, blockState, 3);
                return false;
            }
        }
    }

    // FIXME maybe can now use Bukkit isPreferredTool instead of this method??? IDK if it works the same way as the NMS method
    public static boolean isCorrectTool(@NotNull Block block, @NotNull org.bukkit.inventory.ItemStack tool) {
        final ItemStack itemStack = CraftItemStack.asNMSCopy(tool);
        final net.minecraft.world.level.block.Block nmsBlock = CraftMagicNumbers.getBlock(block.getType());
        final BlockState blockState = nmsBlock.defaultBlockState();
        return itemStack.isCorrectToolForDrops(blockState);
    }
}
