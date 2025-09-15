package gg.mylittleplanet.skyblock.planet.crops.impl;

import gg.mylittleplanet.skyblock.planet.PlanetInstance;
import gg.mylittleplanet.skyblock.planet.crops.CustomCrop;
import lombok.RequiredArgsConstructor;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.block.data.type.Bamboo;
import org.jetbrains.annotations.NotNull;

@RequiredArgsConstructor
public class BambooCustomCrop implements CustomCrop {
    private final @NotNull PlanetInstance planetInstance;
    private final @NotNull Block baseBlock;

    @Override
    public int getMaximumAge() {
        return this.planetInstance.getPlanetData().getPlanetConfig().crops().get(this.getType()).maxAge();
    }

    @Override
    public void setAge(int age) {
        final int currentAge = this.getAge();
        if (age < currentAge)
            throw new IllegalArgumentException("Cannot set the age to be lower than the current age");

        if (age == 1) {
            this.baseBlock.setType(Material.BAMBOO_SAPLING);
            return;
        }

        final int bambooAge = age > 2 ? 1 : 0;

        Block currentBlock = this.baseBlock.getRelative(BlockFace.UP);
        for (int i = 0; i < age; i++) {
            final Material type = currentBlock.getType();
            if (type != Material.BAMBOO && !type.isAir()) break;

            currentBlock.setType(Material.BAMBOO);

            final Bamboo bamboo = (Bamboo) currentBlock.getBlockData();
            final int remaining = (age - i) - 1;
            if (remaining < 3)
                bamboo.setLeaves(Bamboo.Leaves.LARGE);
            else
                bamboo.setLeaves(Bamboo.Leaves.NONE);

            bamboo.setAge(bambooAge);
            currentBlock.setBlockData(bamboo);

            currentBlock = currentBlock.getRelative(BlockFace.UP);
        }
    }

    @Override
    public int getAge() {
        int age = 1;
        Block block = this.baseBlock.getRelative(BlockFace.UP);
        while (block.getType() == Material.BAMBOO || block.getType() == Material.BAMBOO_SAPLING) {
            age++;
            block = block.getRelative(BlockFace.UP);
        }

        return age;
    }

    @Override
    public @NotNull Material getType() {
        return this.baseBlock.getType();
    }
}
