package gg.mylittleplanet.skyblock.player.pet.skin.ability.impl.grid_mine;

import gg.mylittleplanet.skyblock.block.BlockHardnessConfig;
import gg.mylittleplanet.skyblock.player.pet.skin.ability.PetSkinAbilityHandler;
import net.minecraft.world.level.block.state.BlockState;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.craftbukkit.inventory.CraftItemStack;
import org.bukkit.craftbukkit.util.CraftMagicNumbers;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

public class GridMineAbilityHandler extends PetSkinAbilityHandler<GridMineAbility, GridMineAbilityContext> {

    // Directional grid (extends forward from player's facing)
    @Override
    public void apply(@NotNull GridMineAbility ability, @NotNull GridMineAbilityContext context) {
        final int width = Math.max(1, ability.getWidth());
        final int height = Math.max(1, ability.getHeight());
        final int depth = Math.max(1, ability.getDepth());

        final Block originBlock = context.getBlock();
        final Player player = context.getPetInstance().getPlayer().getOnlinePlayer();
        final ItemStack tool = player.getInventory().getItemInMainHand();

        // Get player's facing direction
        final BlockFace facing = player.getFacing();

        // Calculate direction vectors
        int xDir = 0, zDir = 0;
        switch (facing) {
            case NORTH: zDir = -1; break;
            case SOUTH: zDir = 1; break;
            case EAST: xDir = 1; break;
            case WEST: xDir = -1; break;
        }

        final var hardnessMap = BlockHardnessConfig.LIST.get();
        final int originHardness = hardnessMap.getOrDefault(originBlock.getType().name(), -1);

        // Create grid extending in the facing direction
        for (int forward = 0; forward < depth; forward++) {
            for (int horizontal = -(width/2); horizontal <= width/2; horizontal++) {
                for (int vertical = -(height/2); vertical <= height/2; vertical++) {
                    // Skip origin block
                    if (forward == 0 && horizontal == 0 && vertical == 0) continue;


                    int blockX = originBlock.getX();
                    int blockY = originBlock.getY() + vertical;
                    int blockZ = originBlock.getZ();

                    // Apply forward offset
                    blockX += xDir * forward;
                    blockZ += zDir * forward;

                    // Apply horizontal offset (perpendicular to facing)
                    blockX += (zDir != 0 ? horizontal : 0);
                    blockZ += (xDir != 0 ? horizontal : 0);

                    final Block block = originBlock.getWorld().getBlockAt(blockX, blockY, blockZ);

                    if (block.isEmpty() || block.isLiquid()) continue;

                    if (!this.isCorrectTool(block, tool)) {
                        System.out.println("INCORRECT TOOL FOR BLOCK: " + block.getType().name());
                        continue;
                    }

                    // check block hardness against the origin block hardness
                    final String blockName = block.getType().name();
                    if (hardnessMap.containsKey(blockName)) {
                        final int blockHardness = hardnessMap.get(blockName);
                        if (originHardness != -1 && blockHardness > originHardness * 4) {
                            System.out.println("BLOCK TOO HARD TO MINE: " + blockName);
                            continue;
                        }
                    }

                    context.getBlocksToBreak().add(block);
                }
            }
        }
    }

    private boolean isCorrectTool(@NotNull Block block, @NotNull ItemStack tool) {
        final net.minecraft.world.item.ItemStack itemStack = CraftItemStack.asNMSCopy(tool);
        final net.minecraft.world.level.block.Block nmsBlock = CraftMagicNumbers.getBlock(block.getType());
        final BlockState blockState = nmsBlock.defaultBlockState();
        return itemStack.isCorrectToolForDrops(blockState);
    }

    @Override
    public int compare(@NotNull GridMineAbilityContext context, @NotNull GridMineAbility ability, @NotNull GridMineAbility other) {
        final int vol = ability.getWidth() * ability.getHeight() * Math.max(1, ability.getDepth());
        final int otherVol = other.getWidth() * other.getHeight() * Math.max(1, other.getDepth());

        int cmp = Integer.compare(otherVol, vol);
        if (cmp != 0) return cmp;

        cmp = Integer.compare(other.getDepth(), ability.getDepth());
        if (cmp != 0) return cmp;

        return Float.compare(other.getChance(), ability.getChance());
    }

    @Override
    public boolean isComparable() {
        return true;
    }

    @Override
    public boolean isApplyOnEquip() {
        return false;
    }
}
