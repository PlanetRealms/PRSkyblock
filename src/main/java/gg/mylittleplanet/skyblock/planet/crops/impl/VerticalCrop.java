package gg.mylittleplanet.skyblock.planet.crops.impl;

import gg.mylittleplanet.skyblock.planet.PlanetInstance;
import gg.mylittleplanet.skyblock.planet.crops.PlanetCrop;
import gg.mylittleplanet.skyblock.planet.crops.PlanetCropInstance;
import gg.mylittleplanet.skyblock.planet.crops.data.CropData;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class VerticalCrop extends PlanetCropInstance {
    private final @NotNull Material originalMaterial;
    private final @NotNull Set<@NotNull Block> blocks = new HashSet<>();

    public VerticalCrop(@NotNull PlanetInstance planetInstance,
                        @NotNull PlanetCrop planetCrop) {
        super(planetInstance, planetCrop);
        this.originalMaterial = this.baseBlock.getType();
    }

    @Override
    public void initialize() {
        this.blocks.add(this.baseBlock);

        Block block = this.baseBlock.getRelative(BlockFace.UP);
        while (block.getType() == this.originalMaterial) {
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
        while (nextBlock.getType() == this.originalMaterial) {
            this.blocks.remove(nextBlock);
            nextBlock = nextBlock.getRelative(BlockFace.UP);
            removedBlocks.add(nextBlock);
        }

        return removedBlocks;
    }

    @Override
    public void grow() {
        final int currentAge = this.getAge();
        final Material material = this.baseBlock.getType();

        Block currentBlock = this.baseBlock.getRelative(0, currentAge, 0);
        if (!currentBlock.getType().isAir()) return;

        currentBlock.setType(material);
        this.blocks.add(currentBlock);
    }

    @Override
    public boolean canGrow() {
        return this.getAge() < this.getMaximumAge();
    }

    @Override
    public @NotNull CropData getCropData() {
        return this.planetInstance.getPlanetData().getPlanetConfig().crops().get(this.baseBlock.getType());
    }

    @Override
    public boolean isValid() {
        if (this.blocks.isEmpty()) return false;

        return this.baseBlock.getType() == this.originalMaterial;
    }

    @Override
    public boolean isPartOf(@NotNull Block block) {
        return this.blocks.contains(block);
    }

    private int getMaximumAge() {
        return this.getCropData().maxAge();
    }

    private int getAge() {
        return this.blocks.size();
    }
}
