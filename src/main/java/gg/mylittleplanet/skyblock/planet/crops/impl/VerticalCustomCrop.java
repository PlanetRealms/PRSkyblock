package gg.mylittleplanet.skyblock.planet.crops.impl;

import gg.mylittleplanet.skyblock.planet.PlanetInstance;
import gg.mylittleplanet.skyblock.planet.crops.CustomCrop;
import lombok.RequiredArgsConstructor;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.jetbrains.annotations.NotNull;

@RequiredArgsConstructor
public class VerticalCustomCrop implements CustomCrop {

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

        final int diff = age - currentAge;
        final Material material = this.baseBlock.getType();


        Block currentBlock = this.baseBlock.getRelative(0, currentAge, 0);
        for (int i = 0; i < diff; i++) {
            if (!currentBlock.getType().isAir()) break;

            currentBlock.setType(material);
            currentBlock = currentBlock.getRelative(BlockFace.UP);
        }
    }

    @Override
    public int getAge() {
        int age = 1;
        Block block = this.baseBlock.getRelative(BlockFace.UP);
        while (block.getType() == this.baseBlock.getType()) {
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
