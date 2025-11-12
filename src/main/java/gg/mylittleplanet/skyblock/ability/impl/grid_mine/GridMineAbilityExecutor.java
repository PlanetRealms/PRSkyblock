package gg.mylittleplanet.skyblock.ability.impl.grid_mine;

import gg.mylittleplanet.skyblock.ability.execution.AbilityExecutor;
import gg.mylittleplanet.skyblock.block.BlockHardnessConfig;
import net.minecraft.world.level.block.state.BlockState;
import org.bukkit.Location;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.craftbukkit.inventory.CraftItemStack;
import org.bukkit.craftbukkit.util.CraftMagicNumbers;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.util.Vector;
import org.jetbrains.annotations.NotNull;

public class GridMineAbilityExecutor extends AbilityExecutor<GridMineAbility, GridMineAbilityExecutionContext> {

    @Override
    public boolean apply(@NotNull GridMineAbility ability, @NotNull GridMineAbilityExecutionContext context) {
        final Block originBlock = context.getBlock();

        if (!ability.getWhitelist().isEmpty() && !ability.getWhitelist().contains(originBlock.getType())) {
            System.out.println("IS NOT WHITELISTED ORIGINAL: " + originBlock.getType());
            return false;
        }

        final int width = Math.max(1, ability.getWidth());
        final int height = Math.max(1, ability.getHeight());
        final int depth = Math.max(1, ability.getDepth());

        final Player player = context.getPlayer().getOnlinePlayer();
        final ItemStack tool = player.getInventory().getItemInMainHand();

        // Get player's facing direction
        final BlockFace facing = player.getFacing();

        // Calculate direction vectors
        int xDir = 0, zDir = 0;
        switch (facing) {
            case NORTH:
                zDir = -1;
                break;
            case SOUTH:
                zDir = 1;
                break;
            case EAST:
                xDir = 1;
                break;
            case WEST:
                xDir = -1;
                break;
        }

        // Get player's exact look direction for determining bias on even numbers
        final Location playerLoc = player.getEyeLocation();
        final Vector lookDir = playerLoc.getDirection();

        // Calculate grid bounds with proper handling for even/odd numbers
        final int horizontalMin, horizontalMax;
        final int verticalMin, verticalMax;

        if (width % 2 == 1) {
            // Odd width: center around 0
            horizontalMin = -(width / 2);
            horizontalMax = width / 2;
        } else {
            // Even width: bias based on look direction
            if (shouldBiasPositive(lookDir, facing, true)) {
                horizontalMin = -(width / 2 - 1);
                horizontalMax = width / 2;
            } else {
                horizontalMin = -(width / 2);
                horizontalMax = width / 2 - 1;
            }
        }

        if (height % 2 == 1) {
            // Odd height: center around 0
            verticalMin = -(height / 2);
            verticalMax = height / 2;
        } else {
            // Even height: bias based on vertical look direction
            if (lookDir.getY() > 0) {
                // Looking up: bias upward
                verticalMin = -(height / 2 - 1);
                verticalMax = height / 2;
            } else {
                // Looking down or level: bias downward
                verticalMin = -(height / 2);
                verticalMax = height / 2 - 1;
            }
        }

        final var hardnessMap = BlockHardnessConfig.LIST.get();
        final int originHardness = hardnessMap.getOrDefault(originBlock.getType().name(), -1);

        // Create grid extending in the facing direction
        for (int forward = 0; forward < depth; forward++) {
            for (int horizontal = horizontalMin; horizontal <= horizontalMax; horizontal++) {
                for (int vertical = verticalMin; vertical <= verticalMax; vertical++) {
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
                    blockZ += (xDir != 0 ? -horizontal : 0); // Note: negative for EAST/WEST

                    final Block block = originBlock.getWorld().getBlockAt(blockX, blockY, blockZ);

                    if (block.isEmpty() || block.isLiquid()) continue;

                    if (!ability.getWhitelist().isEmpty() && !ability.getWhitelist().contains(block.getType())) {
                        System.out.println("IS NOT WHITELISTED: " + block.getType());
                        continue;
                    }

                    System.out.println("MODE = " + ability.getMode());
                    if (!this.isCorrectTool(block, tool) &&
                            // FIXME might need to change the tool? Idk, waiting for client answer
                            !(ability.getMode() == GridMineAbility.Mode.FARMING && tool.getType().name().endsWith("_HOE"))
                    ) {
                        System.out.println("IS NOT CORRECT TOOL: " + block.getType());
                        continue;
                    }

                    // Check block hardness against the origin block hardness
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

        return true;
    }

    /**
     * Determines whether to bias toward positive or negative side for even-numbered grids
     * based on the player's exact look direction
     */
    private boolean shouldBiasPositive(Vector lookDir, BlockFace facing, boolean horizontal) {
        if (!horizontal)
            // For vertical, bias up if looking up
            return lookDir.getY() > 0;

        // For horizontal, check the perpendicular component
        return switch (facing) {
            case NORTH, SOUTH ->
                // When facing north/south, horizontal offset is on X axis
                // Positive bias means right side (positive X)
                    lookDir.getX() > 0;
            case EAST, WEST ->
                // When facing east/west, horizontal offset is on Z axis
                // Positive bias means right side relative to facing
                    lookDir.getZ() > 0;
            default -> true;
        };
    }

    private boolean isCorrectTool(@NotNull Block block, @NotNull ItemStack tool) {
        final net.minecraft.world.item.ItemStack itemStack = CraftItemStack.asNMSCopy(tool);
        final net.minecraft.world.level.block.Block nmsBlock = CraftMagicNumbers.getBlock(block.getType());
        final BlockState blockState = nmsBlock.defaultBlockState();
        return itemStack.isCorrectToolForDrops(blockState);
    }

    // FIXME will cause issues because it cannot be used multiple times
    @Override
    public int compare(@NotNull GridMineAbilityExecutionContext context, @NotNull GridMineAbility ability, @NotNull GridMineAbility other) {
        final int vol = ability.getWidth() * ability.getHeight() * Math.max(1, ability.getDepth());
        final int otherVol = other.getWidth() * other.getHeight() * Math.max(1, other.getDepth());

        int cmp = Integer.compare(otherVol, vol);
        if (cmp != 0) return cmp;

        return Integer.compare(other.getDepth(), ability.getDepth());
    }

    @Override
    public boolean isCorrectType(@NotNull GridMineAbilityExecutionContext context, @NotNull GridMineAbility ability) {
        return context.getMode() == ability.getMode();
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