package com.planetrealms.skyblock.planet.crops.impl;

import com.planetrealms.skyblock.planet.PlanetInstance;
import com.planetrealms.skyblock.planet.crops.CropType;
import com.planetrealms.skyblock.planet.crops.PlanetCrop;
import com.planetrealms.skyblock.planet.crops.PlanetCropInstance;
import com.planetrealms.skyblock.planet.crops.data.CropData;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.block.data.Ageable;
import org.bukkit.block.data.Directional;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;
import java.util.stream.Collectors;

public class DirectionalCrop extends PlanetCropInstance {
    private static final BlockFace[] BLOCK_FACES = { BlockFace.EAST, BlockFace.WEST, BlockFace.NORTH, BlockFace.SOUTH };
    private final @NotNull Material blockMaterial;
    private @Nullable Block relative;
    private boolean broken;

    public DirectionalCrop(@NotNull PlanetInstance planetInstance,
                           @NotNull PlanetCrop planetCrop) {
        super(planetInstance, planetCrop);
        this.blockMaterial = this.toBaseMaterial(this.baseBlock.getType());
    }

    @Override
    public void initialize() {
        if (this.baseBlock.getBlockData() instanceof Directional directional)
            this.relative = this.baseBlock.getRelative(directional.getFacing());
    }

    @Override
    public @NotNull List<@NotNull Block> onBreak(@NotNull Block block) {
        if (this.relative != null && this.relative.equals(block)) {
            this.relative = null;
            return List.of(block);
        }

        this.broken = true;

        return List.of(this.baseBlock);
    }

    @Override
    public void grow() {
        final Ageable ageable = (Ageable) this.baseBlock.getBlockData();
        if (ageable.getAge() == ageable.getMaximumAge()) {
            final Set<BlockFace> remainingFaces = Arrays.stream(BLOCK_FACES).collect(Collectors.toSet());

            BlockFace blockFace = this.getRandomFacing();
            Block possibleRelative = this.baseBlock.getRelative(blockFace);

            while (!remainingFaces.isEmpty() && !this.isValidBlock(possibleRelative)) {
                remainingFaces.remove(blockFace);

                blockFace = this.getRandomFacing();
                possibleRelative = this.baseBlock.getRelative(blockFace);
            }

            if (possibleRelative.getType() != Material.AIR) return; // if we get to here, no available spots were found

            this.baseBlock.setType(this.toAttachedMaterial(this.blockMaterial));

            final Directional directional = (Directional) this.baseBlock.getBlockData();
            directional.setFacing(blockFace);
            this.baseBlock.setBlockData(directional);


            this.relative = possibleRelative;
            this.relative.setType(this.blockMaterial);

            return;
        }

        ageable.setAge(ageable.getAge() + 1);
        this.baseBlock.setBlockData(ageable);
    }

    @Override
    public boolean canGrow() {
        if (this.relative != null) return false;

        final Ageable ageable = (Ageable) this.baseBlock.getBlockData();
        return ageable.getAge() <= ageable.getMaximumAge();
    }

    @Override
    public @NotNull CropData getCropData() {
        return this.planetInstance.getPlanetData().getPlanetConfig().crops().get(this.toBaseMaterial(this.baseBlock.getType()));
    }

    @Override
    public boolean isValid() {
        return !this.broken && CropType.DIRECTIONAL.matches(this.baseBlock);
    }

    @Override
    public boolean isPartOf(@NotNull Block block) {
        return block.equals(this.baseBlock) || block.equals(this.relative);
    }

    private Material toBaseMaterial(Material material) {
        return switch (material) {
            case PUMPKIN_STEM, ATTACHED_PUMPKIN_STEM -> Material.PUMPKIN;
            case MELON_STEM, ATTACHED_MELON_STEM -> Material.MELON;
            default -> throw new IllegalStateException("Unexpected value: " + material);
        };
    }

    private Material toAttachedMaterial(Material material) {
        return switch (material) {
            case PUMPKIN -> Material.ATTACHED_PUMPKIN_STEM;
            case MELON -> Material.ATTACHED_MELON_STEM;
            default -> throw new IllegalStateException("Unexpected value: " + material);
        };
    }

    private BlockFace getRandomFacing() {
        final int index = ThreadLocalRandom.current().nextInt(BLOCK_FACES.length);
        return BLOCK_FACES[index];
    }

    private boolean isValidBlock(Block block) {
        final Material relative = block.getRelative(BlockFace.DOWN).getType();
        return block.getType() == Material.AIR && relative.isSolid();
    }
}
