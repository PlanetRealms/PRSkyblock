package gg.mylittleplanet.skyblock.planet.crops.impl;

import gg.mylittleplanet.skyblock.planet.PlanetInstance;
import gg.mylittleplanet.skyblock.planet.crops.PlanetCrop;
import gg.mylittleplanet.skyblock.planet.crops.PlanetCropInstance;
import gg.mylittleplanet.skyblock.planet.crops.data.CropData;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.block.data.type.Bamboo;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class BambooCrop extends PlanetCropInstance {
    private final @NotNull Set<@NotNull Block> blocks = new HashSet<>();

    public BambooCrop(@NotNull PlanetInstance planetInstance,
                      @NotNull PlanetCrop planetCrop) {
        super(planetInstance, planetCrop);
    }

    @Override
    public void initialize() {
        this.blocks.add(this.baseBlock);

        Block block = this.baseBlock.getRelative(BlockFace.UP);
        while (block.getType() == Material.BAMBOO || block.getType() == Material.BAMBOO_SAPLING) {
            this.blocks.add(block);
            block = block.getRelative(BlockFace.UP);
        }
    }

    @Override
    public @NotNull List<@NotNull Block> onBreak(@NotNull Block block) {
        this.blocks.remove(block);

        final List<Block> removedBlocks = new ArrayList<>();
        removedBlocks.add(block);

        Block nextBlock = block.getRelative(BlockFace.UP);
        removedBlocks.add(nextBlock);
        while (nextBlock.getType() == Material.BAMBOO || nextBlock.getType() == Material.BAMBOO_SAPLING) {
            this.blocks.remove(nextBlock);
            nextBlock = nextBlock.getRelative(BlockFace.UP);
            removedBlocks.add(nextBlock);
        }

        return removedBlocks;
    }

    @Override
    public void grow() {
        final int newAge = this.getAge() + 1;
        final int bambooAge = newAge > 2 ? 1 : 0;

        this.blocks.clear();
        this.blocks.add(this.baseBlock);

        Block currentBlock = this.baseBlock.getRelative(BlockFace.UP);
        for (int i = 0; i < newAge - 1; i++) {
            final Material type = currentBlock.getType();
            if (type != Material.BAMBOO && !type.isAir()) break;

            currentBlock.setType(Material.BAMBOO);

            final Bamboo bamboo = (Bamboo) currentBlock.getBlockData();
            final int remaining = (newAge - i) - 1;
            if (remaining < 3)
                bamboo.setLeaves(Bamboo.Leaves.LARGE);
            else
                bamboo.setLeaves(Bamboo.Leaves.NONE);

            bamboo.setAge(bambooAge);
            currentBlock.setBlockData(bamboo);

            this.blocks.add(currentBlock);

            currentBlock = currentBlock.getRelative(BlockFace.UP);
        }
    }

    @Override
    public boolean canGrow() {
        return this.getAge() < this.getMaximumAge();
    }

    @Override
    public @NotNull CropData getCropData() {
        return this.planetInstance.getPlanetData().getPlanetConfig().crops().get(Material.BAMBOO);
    }

    @Override
    public boolean isValid() {
        if (this.blocks.isEmpty()) return false;

        final Material material = this.baseBlock.getType();
        return material == Material.BAMBOO ||
                material == Material.BAMBOO_SAPLING;
    }

    @Override
    public boolean isPartOf(@NotNull Block block) {
        return this.blocks.contains(block);
    }

    private int getAge() {
        return this.blocks.size();
    }

    private int getMaximumAge() {
        return this.getCropData().maxAge();
    }
}
